package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NotePlainTextTest {
    @Test
    void returnsNullForNullContent() {
        assertThat(NotePlainText.fromHtml(null)).isNull();
    }

    @Test
    void stripsTagsAndCollapsesWhitespace() {
        final String html = "<h1>Title</h1>\n<p>First   <b>bold</b></p><p>Second</p>";
        assertThat(NotePlainText.fromHtml(html))
                .isEqualTo("Title First bold Second");
    }

    @Test
    void decodesEntities() {
        final String html = "<p>a &amp; b &lt;c&gt; &quot;d&quot; &#39;e&#39;&nbsp;f</p>";
        assertThat(NotePlainText.fromHtml(html))
                .isEqualTo("a & b <c> \"d\" 'e' f");
    }

    @Test
    void decodesAmpersandOnlyOnce() {
        assertThat(NotePlainText.fromHtml("&amp;lt;")).isEqualTo("&lt;");
    }

    @Test
    void removesScriptsAndStyles() {
        final String html = "<style>p{color:red}</style><p>x</p><script>y()</script>";
        assertThat(NotePlainText.fromHtml(html))
                .isEqualTo("x");
    }
}
