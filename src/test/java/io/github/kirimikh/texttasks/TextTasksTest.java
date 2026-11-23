package io.github.kirimikh.texttasks;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import io.github.kirimikh.texttasks.io.TextFileReader;
import io.github.kirimikh.texttasks.service.LeftAlignFormatter;
import io.github.kirimikh.texttasks.service.WordCounter;

class TextTasksTest {
    @TempDir
    Path directory;
    private final WordCounter counter = new WordCounter();
    private final LeftAlignFormatter formatter = new LeftAlignFormatter();

    @Test
    void countsWordsIgnoringCaseAndPunctuation() {
        String text = "! Java, JAVA; я Я. ёж ЁЖ 123 JavaScript";
        Map<String, Long> expected = Map.of("java", 2L, "я", 2L, "ёж", 2L,
                "javascript", 1L);
        assertEquals(expected, counter.countUsingString(text));
        assertEquals(expected, counter.countUsingStream(text));
        assertEquals(Map.of(), counter.countUsingString(""));
        assertEquals(Map.of(), counter.countUsingStream("123, !"));
    }

    @Test
    void wrapsWholeWordsAtExactBoundaryAndNormalizesWhitespace() {
        String text = "  один\tдва   три\nчетыре  ";
        String expected = "один два\nтри\nчетыре";
        assertEquals(expected, formatter.formatUsingString(text, 8));
        assertEquals(expected, formatter.formatUsingStream(text, 8));
        assertEquals("один два", formatter.formatUsingString("один два", 8));
        assertEquals("один два", formatter.formatUsingStream("один два", 8));
        assertEquals("😀 😀\na", formatter.formatUsingString("😀 😀 a", 3));
        assertEquals("😀 😀\na", formatter.formatUsingStream("😀 😀 a", 3));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " \t\n", "a", "a b", "a  bb\tccc\ndddd",
            "ёж ель ёж", "a\u2003bb" })
    void bothSolutionsAgreeAndEveryLineFits(String text) {
        assertEquals(counter.countUsingString(text),
                counter.countUsingStream(text));
        for (int width = 4; width <= 12; width++) {
            String formatted = formatter.formatUsingString(text, width);
            assertEquals(formatted, formatter.formatUsingStream(text, width));
            final int limit = width;
            assertTrue(formatted.lines().allMatch(
                    line -> line.codePointCount(0, line.length()) <= limit));
            assertFalse(formatted.contains("  "));
            assertFalse(formatted.contains("\t"));
        }
    }

    @Test
    void rejectsImpossibleWidthsAndWordsLongerThanLine() {
        for (int width : new int[] { 0, -1 }) {
            assertThrows(IllegalArgumentException.class,
                    () -> formatter.formatUsingString("", width));
            assertThrows(IllegalArgumentException.class,
                    () -> formatter.formatUsingStream("", width));
        }
        assertThrows(IllegalArgumentException.class,
                () -> formatter.formatUsingString("longword", 3));
        assertThrows(IllegalArgumentException.class,
                () -> formatter.formatUsingStream("longword", 3));
        assertEquals("a\nb", formatter.formatUsingString("a b", 1));
        assertEquals("a\nb", formatter.formatUsingStream("a b", 1));
    }

    @Test
    void readsUtf8RunsBothTasksAndRejectsBadArguments() throws IOException {
        Path input = directory.resolve("input.txt");
        Files.writeString(input, "Java Java!\nЁж");
        assertEquals("Java Java!\nЁж", new TextFileReader().read(input));
        Main.main(new String[0]);
        Main.main(new String[] { input.toString() });
        Main.main(new String[] { input.toString(), "10" });
        assertThrows(IllegalArgumentException.class,
                () -> Main.main(new String[] { "a", "b", "c" }));
        assertThrows(NumberFormatException.class,
                () -> Main.main(new String[] { input.toString(), "bad" }));
        assertThrows(IOException.class, () -> Main.main(
                new String[] { directory.resolve("missing.txt").toString() }));
    }
}
