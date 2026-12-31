package com.cycrilabs.vuestra.agentsessions.core.files.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.api.Assertions.tuple;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileContent;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class AgentSessionFileValidatorTest {
    private static final String HASH =
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
    private static final String OTHER_HASH =
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

    @ParameterizedTest
    @ValueSource(strings = {
            "0b1c.jsonl",
            "0b1c/subagents/agent-1.jsonl.gz",
            "0b1c/tool-results/übersicht 1.txt",
            ".hidden/..name/name..",
            "mcp:tool/c:d",
            "\uD83D\uDE00.txt"
    })
    void relativePathsAreValid(final String name) {
        assertThatCode(() -> AgentSessionFileValidator.validate(List.of(file(name)),
                contents(1))).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            " ",
            "/etc/passwd",
            "//server/share",
            "..",
            "../secret",
            "a/../../secret",
            "a/..",
            ".",
            "./a",
            "a/./b",
            "a//b",
            "a/ /b",
            "a/",
            "a\\b",
            "..\\secret",
            "C:/Windows",
            "c:file",
            "a\u0000b",
            "a\nb",
            "a\u007Fb",
            "a\u0085b",
            "a\uD83Db"
    })
    void otherNamesAreInvalid(final String name) {
        assertThat(problems(List.of(file(name)), contents(1)))
                .extracting(APIErrorDetailDTO::getSource)
                .containsExactly("files[0].name");
    }

    @Test
    void theLengthOfNamesIsLimited() {
        final String longest = "a".repeat(StoreAgentSessionFileDTO.MAX_NAME_LENGTH);

        assertThatCode(() -> AgentSessionFileValidator.validate(List.of(file(longest)),
                contents(1))).doesNotThrowAnyException();
        assertThat(problems(List.of(file(longest + "a")), contents(1))).hasSize(1);
    }

    @Test
    void namesAreUnique() {
        assertThat(problems(List.of(file("a"), file("b"), file("a")), contents(3)))
                .extracting(APIErrorDetailDTO::getSource, APIErrorDetailDTO::getDetail)
                .containsExactly(tuple("files[2].name", "Another file has the same name."));
    }

    @Test
    void theHashMustMatchTheContentAtTheSamePosition() {
        final List<StoreAgentSessionFileDTO> files = List.of(file("a"),
                new StoreAgentSessionFileDTO("b", null, OTHER_HASH));

        assertThatCode(() -> AgentSessionFileValidator.validate(files,
                List.of(content(HASH), content(OTHER_HASH)))).doesNotThrowAnyException();
        assertThat(problems(files, List.of(content(OTHER_HASH), content(HASH))))
                .extracting(APIErrorDetailDTO::getSource)
                .containsExactly("files[0].sha256", "files[1].sha256");
    }

    @Test
    void theHashIsRequiredInAnyCase() {
        assertThatCode(() -> AgentSessionFileValidator.validate(List.of(
                new StoreAgentSessionFileDTO("a", null, HASH.toUpperCase(Locale.ROOT))),
                contents(1))).doesNotThrowAnyException();
        assertThat(problems(List.of(new StoreAgentSessionFileDTO("a", null, null)), contents(1)))
                .extracting(APIErrorDetailDTO::getSource)
                .containsExactly("files[0].sha256");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "application/gzip", "application/vnd.api+json",
            "text/plain; charset=utf-8" })
    void theMimeTypeIsOptional(final String mimeType) {
        assertThatCode(() -> AgentSessionFileValidator.validate(
                List.of(new StoreAgentSessionFileDTO("a", mimeType, HASH)), contents(1)))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = { "gzip", "*/*", "text/", "text/plain\r\nX-Header: a", "a b/c" })
    void anInvalidMimeTypeIsRejected(final String mimeType) {
        assertThat(problems(List.of(new StoreAgentSessionFileDTO("a", mimeType, HASH)),
                contents(1)))
                .extracting(APIErrorDetailDTO::getSource)
                .containsExactly("files[0].mimeType");
    }

    @Test
    void thereMustBeAsManyDescriptionsAsContents() {
        assertThat(problems(List.of(file("a"), file("b")), contents(1)))
                .extracting(APIErrorDetailDTO::getDetail)
                .containsExactly("The numbers of descriptions (2) and of uploaded files (1) differ.");
        assertThat(problems(List.of(file("a")), contents(2))).hasSize(1);
        assertThat(problems(List.of(file("a")), contents(0))).hasSize(1);
    }

    @Test
    void atLeastOneFileIsRequired() {
        assertThat(problems(null, contents(0))).hasSize(1);
        assertThat(problems(List.of(), contents(0))).hasSize(1);
        assertThat(problems(List.of(), contents(1))).hasSize(1);
    }

    @Test
    void aMissingDescriptionIsAProblem() {
        assertThat(problems(Arrays.asList(file("a"), null), contents(2)))
                .extracting(APIErrorDetailDTO::getSource)
                .containsExactly("files[1]");
    }

    private static List<APIErrorDetailDTO> problems(final List<StoreAgentSessionFileDTO> files,
            final List<AgentSessionFileContent> contents) {
        return catchThrowableOfType(InvalidAgentSessionException.class,
                () -> AgentSessionFileValidator.validate(files, contents)).getDetails();
    }

    private static StoreAgentSessionFileDTO file(final String name) {
        return new StoreAgentSessionFileDTO(name, "application/gzip", HASH);
    }

    private static List<AgentSessionFileContent> contents(final int count) {
        return Collections.nCopies(count, content(HASH));
    }

    private static AgentSessionFileContent content(final String sha256) {
        return new AgentSessionFileContent(Path.of("content"), 3, sha256);
    }
}
