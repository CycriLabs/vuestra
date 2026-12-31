package com.cycrilabs.vuestra.agentsessions.core.files.control;

import static com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException.detail;

import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileContent;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.StoreAgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * The rules of the uploaded files of a session. Clients restore the files under their names, so a
 * name must not lead out of the directory they choose.
 */
final class AgentSessionFileValidator {
    private static final Pattern DRIVE_LETTER = Pattern.compile("^[A-Za-z]:.*", Pattern.DOTALL);
    /**
     * Type and subtype, without wildcards, with optional parameters; anything else could not be
     * sent as content type of the download.
     */
    private static final Pattern MIME_TYPE = Pattern.compile(
            "[\\w!#$&^.+-]+/[\\w!#$&^.+-]+(; ?[\\w!#$&^.+-]+=[\\w!#$&^.+-]+)*");

    private AgentSessionFileValidator() {
    }

    /**
     * Check the descriptions against each other and against the received contents.
     *
     * @throws InvalidAgentSessionException
     *         with all problems found
     */
    static void validate(final List<StoreAgentSessionFileDTO> files,
            final List<AgentSessionFileContent> contents) {
        if (files == null || files.isEmpty()) {
            throw new InvalidAgentSessionException("files", "At least one file is required.");
        }
        if (files.size() != contents.size()) {
            throw new InvalidAgentSessionException("files", MessageFormat.format(
                    "The numbers of descriptions ({0}) and of uploaded files ({1}) differ.",
                    Integer.toString(files.size()), Integer.toString(contents.size())));
        }
        final List<APIErrorDetailDTO> problems = new ArrayList<>();
        final Set<String> names = new HashSet<>();
        for (int i = 0; i < files.size(); i++) {
            final String source = "files[" + i + "]";
            final StoreAgentSessionFileDTO file = files.get(i);
            if (file == null) {
                problems.add(detail(source, "The description of the file is missing."));
                continue;
            }
            nameProblem(file.getName())
                    .or(() -> names.add(file.getName())
                              ? Optional.empty()
                              : Optional.of("Another file has the same name."))
                    .ifPresent(problem -> problems.add(detail(source + ".name", problem)));
            if (!isValidMimeType(file.getMimeType())) {
                problems.add(detail(source + ".mimeType", "The MIME type is invalid."));
            }
            if (!contents.get(i).sha256().equalsIgnoreCase(file.getSha256())) {
                problems.add(detail(source + ".sha256",
                        "The hash does not match the uploaded content."));
            }
        }
        if (!problems.isEmpty()) {
            throw new InvalidAgentSessionException(problems);
        }
    }

    private static Optional<String> nameProblem(final String name) {
        if (name == null || name.isBlank()) {
            return Optional.of("The name is missing.");
        }
        if (name.length() > StoreAgentSessionFileDTO.MAX_NAME_LENGTH) {
            return Optional.of("The name is longer than "
                    + StoreAgentSessionFileDTO.MAX_NAME_LENGTH + " characters.");
        }
        // an unpaired surrogate cannot be stored
        if (name.chars().anyMatch(Character::isISOControl)
                || !StandardCharsets.UTF_8.newEncoder().canEncode(name)) {
            return Optional.of("The name contains invalid characters.");
        }
        if (name.contains("\\") || name.startsWith("/") || DRIVE_LETTER.matcher(name).matches()) {
            return Optional.of("The name must be a relative path with \"/\" as separator.");
        }
        for (final String segment : name.split("/", -1)) {
            if (segment.isBlank() || ".".equals(segment) || "..".equals(segment)) {
                return Optional.of(
                        "The name must not contain empty, \".\" or \"..\" path segments.");
            }
        }
        return Optional.empty();
    }

    private static boolean isValidMimeType(final String mimeType) {
        return mimeType == null || mimeType.isBlank()
                || mimeType.length() <= StoreAgentSessionFileDTO.MAX_MIME_TYPE_LENGTH
                && MIME_TYPE.matcher(mimeType).matches();
    }
}
