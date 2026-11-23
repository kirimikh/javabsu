package io.github.kirimikh.textbook;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import io.github.kirimikh.textbook.comparator.WordLetterComparator;
import io.github.kirimikh.textbook.entity.*;
import io.github.kirimikh.textbook.io.TextFileReader;
import io.github.kirimikh.textbook.io.TextFileWriter;
import io.github.kirimikh.textbook.parser.TextParser;
import io.github.kirimikh.textbook.service.TextSortingService;

class TextbookTest {
    @TempDir
    Path directory;
    private final TextParser parser = new TextParser();
    private final TextSortingService service = new TextSortingService();

    @Test
    void parsesActualHierarchyAndNormalizesHorizontalWhitespace() {
        Text text = parser
                .parse("  Java,\tязык!  Класс A?\n\n\tint   x=42;\r\n");
        assertEquals("Java, язык! Класс A?\nint x=42;", text.getText());
        assertEquals(2, text.paragraphs().size());
        Paragraph first = text.paragraphs().getFirst();
        assertEquals(2, first.sentences().size());
        Sentence sentence = first.sentences().getFirst();
        assertEquals(2, sentence.lexemes().size());
        Lexeme lexeme = sentence.lexemes().getFirst();
        assertInstanceOf(Word.class, lexeme.parts().getFirst());
        assertInstanceOf(PunctuationMark.class, lexeme.parts().getLast());
        Word word = lexeme.getWords().getFirst();
        assertEquals(4, word.getSymbols().size());
        assertEquals("J", word.getSymbols().getFirst().getText());
        assertEquals(List.of("Java", "язык", "Класс", "A", "int", "x"),
                text.getWords().stream().map(Word::getText).toList());
        assertTrue(text.paragraphs().getLast().sentences().getFirst().lexemes()
                .getLast().parts().stream().anyMatch(Symbol.class::isInstance));
    }

    @Test
    void sortsByAscendingLetterCountThenAlphabeticallyAndKeepsDuplicates() {
        Text text = parser.parse("banana pear kiwi apple Banana pear.");
        assertEquals("kiwi apple pear pear banana Banana",
                service.formatSortedWords(text, 'a'));
        assertEquals(service.formatSortedWords(text, 'a'),
                service.formatSortedWords(text, 'A'));
        assertEquals("banana pear kiwi apple Banana pear.", text.getText());
        WordLetterComparator comparator = new WordLetterComparator('a');
        assertTrue(
                comparator.compare(new Word("pear"), new Word("banana")) < 0);
        assertTrue(comparator.compare(new Word("pear"), new Word("apple")) > 0);
        assertEquals(0, comparator.compare(new Word("Pear"), new Word("pear")));
        assertEquals("еда ёж ель жук",
                service.formatSortedWords(parser.parse("жук ёж ель еда"), 'я'));
        assertThrows(IllegalArgumentException.class,
                () -> service.sortWords(text, '1'));
    }

    @Test
    void representsUnicodeAndEmptyTexts() {
        assertEquals("😀", new Symbol(0x1F600).getText());
        assertThrows(IllegalArgumentException.class, () -> new Symbol(-1));
        assertThrows(IllegalArgumentException.class,
                () -> new Symbol(0x110000));
        Word word = new Word("Абракадабра");
        assertEquals(5, word.countLetter('а'));
        assertEquals(5, word.countLetter('А'));
        assertEquals(0, word.countLetter('ё'));
        assertThrows(UnsupportedOperationException.class,
                () -> word.getSymbols().clear());
        assertEquals("😀!", parser.parse("😀!").getText());
        Text empty = parser.parse(" \t\n\n");
        assertTrue(empty.paragraphs().isEmpty());
        assertEquals("", empty.getText());
        assertEquals("", service.formatSortedWords(empty, 'а'));
    }

    @Test
    void componentsDefensivelyCopyTheirChildren() {
        List<TextComponent> parts = new ArrayList<>();
        parts.add(new Word("Java"));
        Lexeme lexeme = new Lexeme(parts);
        parts.clear();
        assertEquals("Java", lexeme.getText());
        assertThrows(UnsupportedOperationException.class,
                () -> lexeme.parts().clear());
        Sentence sentence = new Sentence(List.of(lexeme));
        Paragraph paragraph = new Paragraph(List.of(sentence));
        Text text = new Text(List.of(paragraph));
        assertThrows(UnsupportedOperationException.class,
                () -> sentence.lexemes().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> paragraph.sentences().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> text.paragraphs().clear());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "123", "a b", "!" })
    void rejectsInvalidWords(String value) {
        assertThrows(IllegalArgumentException.class, () -> new Word(value));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "ab", "12", " ", "!!" })
    void rejectsInvalidPunctuation(String value) {
        assertThrows(IllegalArgumentException.class,
                () -> new PunctuationMark(value));
    }

    @Test
    void readsAndWritesUtf8IncludingNestedOutputDirectories()
            throws IOException {
        Path input = directory.resolve("input.txt");
        Path output = directory.resolve("nested/result.txt");
        Files.writeString(input, "Абракадабра Java");
        assertEquals("Абракадабра Java", new TextFileReader().read(input));
        new TextFileWriter().write(output, "Java Абракадабра");
        assertEquals("Java Абракадабра", Files.readString(output));
        assertThrows(IOException.class, () -> new TextFileReader()
                .read(directory.resolve("missing.txt")));
        assertThrows(IOException.class, () -> new TextFileWriter()
                .write(directory, "cannot overwrite directory"));
    }

    @Test
    void runsFileToFilePipelineAndValidatesArguments() throws IOException {
        Path input = directory.resolve("input.txt");
        Path output = directory.resolve("result.txt");
        Files.writeString(input, "pear\t  banana apple kiwi");
        Main.main(new String[] { input.toString(), output.toString(), "a" });
        assertEquals("kiwi apple pear banana", Files.readString(output));
        Main.main(new String[0]);
        assertTrue(Files.exists(Path.of("output/result.txt")));
        assertThrows(IllegalArgumentException.class,
                () -> Main.main(new String[] { input.toString() }));
        assertThrows(IllegalArgumentException.class, () -> Main.main(
                new String[] { input.toString(), output.toString(), "aa" }));
        assertThrows(IllegalArgumentException.class, () -> Main.main(
                new String[] { input.toString(), output.toString(), "" }));
        assertThrows(IllegalArgumentException.class, () -> Main.main(
                new String[] { input.toString(), output.toString(), "1" }));
    }
}
