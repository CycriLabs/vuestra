package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class NoteLinkExtractorTest {
    private static final UUID SELF = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID A = UUID.fromString("6f1c2a3b-4d5e-4f60-8a7b-9c0d1e2f3a4b");
    private static final UUID B = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee");

    @Test
    void extractsLinksFromHtmlAttributes() {
        final String html = "<a data-note-link=\"" + A + "\">A</a> <span data-note-link='" + B
                + "'>B</span>";
        assertThat(NoteLinkExtractor.extract(SELF, html)).containsExactly(A, B);
    }

    @Test
    void extractsLinksFromEscapedHtmlInJson() {
        final String body = "{\"html\":\"<a data-note-link=\\\"" + A + "\\\">A</a>\"}";
        assertThat(NoteLinkExtractor.extract(SELF, body)).containsExactly(A);
    }

    @Test
    void extractsLinksFromJsonBody() {
        final String body = "{\"elements\":[{\"noteLink\": \"" + B + "\"},{\"noteLink\":\"" + A
                + "\"}]}";
        assertThat(NoteLinkExtractor.extract(SELF, null, body)).containsExactly(B, A);
    }

    @Test
    void returnsDistinctLinksExcludingSelfAndIgnoresCase() {
        final String html = "<a data-note-link=\"" + A.toString().toUpperCase() + "\"></a>"
                + "<a data-note-link=\"" + A + "\"></a><a data-note-link=\"" + SELF + "\"></a>";
        assertThat(NoteLinkExtractor.extract(SELF, html)).containsExactly(A);
    }

    @Test
    void ignoresInvalidIds() {
        assertThat(NoteLinkExtractor.extract(SELF, "<a data-note-link=\"not-a-uuid\"></a>"))
                .isEmpty();
    }
}
