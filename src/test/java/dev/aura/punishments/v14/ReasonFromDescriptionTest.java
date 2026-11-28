package dev.aura.punishments.v14;

import dev.aura.punishments.util.Text;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 2.0.0: the incident description is typed once and is the reason of a punishment issued from the case. */
class ReasonFromDescriptionTest {
    @Test
    void aDescriptionThatFitsIsTheReasonUnchanged() {
        assertEquals("Griefed the spawn.", Text.reasonFrom("Griefed the spawn.", 250));
        assertEquals("a".repeat(250), Text.reasonFrom("a".repeat(250), 250));
        assertEquals("Griefed the spawn.", Text.reasonFrom("  Griefed   the\nspawn.  ", 250), "whitespace is tidied like every other text");
    }

    @Test
    void aLongerOneEndsAtTheLastWholeWordWithAnEllipsis() {
        String text = "word ".repeat(80).strip();
        String r = Text.reasonFrom(text, 100);
        assertTrue(r.length() <= 100, String.valueOf(r.length()));
        assertTrue(r.endsWith("word…"), r);
        assertTrue(text.startsWith(r.substring(0, r.length() - 1)));
    }

    @Test
    void oneVeryLongWordIsCutAtTheLimit() {
        String r = Text.reasonFrom("x".repeat(500), 100);
        assertEquals(100, r.length());
        assertTrue(r.endsWith("…"));
    }

    @Test
    void neverCutsInsideASurrogatePair() {
        String emoji = "😀";
        String r = Text.reasonFrom("a".repeat(98) + emoji + emoji + emoji, 100);
        assertTrue(r.length() <= 100);
        for (int i = 0; i < r.length(); i++) {
            if (Character.isHighSurrogate(r.charAt(i))) assertTrue(i + 1 < r.length() && Character.isLowSurrogate(r.charAt(i + 1)), "broken pair in " + r);
        }
    }

    @Test
    void nothingGivesNothing() {
        assertEquals("", Text.reasonFrom(null, 100));
        assertEquals("", Text.reasonFrom("   ", 100));
    }
}
