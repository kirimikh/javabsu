package io.github.kirimikh.textbook.parser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import io.github.kirimikh.textbook.entity.*;

public final class TextParser {
    private static final Pattern PART = Pattern.compile(
            "(?<word>[\\p{L}\\p{M}]+)|(?<punct>[\\p{P}\\p{S}])|(?<symbol>.)");

    public Text parse(String source) {
        String normalized = source.replaceAll("\\h+", " ");
        List<Paragraph> paragraphs = Arrays.stream(normalized.split("\\R+"))
                .map(String::strip).filter(line -> !line.isEmpty())
                .map(this::parseParagraph).toList();
        return new Text(paragraphs);
    }

    private Paragraph parseParagraph(String value) {
        List<Sentence> sentences = Arrays.stream(value.split("(?<=[.!?]) "))
                .map(this::parseSentence).toList();
        return new Paragraph(sentences);
    }

    private Sentence parseSentence(String value) {
        List<Lexeme> lexemes = Arrays.stream(value.split(" "))
                .map(this::parseLexeme).toList();
        return new Sentence(lexemes);
    }

    private Lexeme parseLexeme(String value) {
        List<TextComponent> parts = new ArrayList<>();
        Matcher matcher = PART.matcher(value);
        while (matcher.find()) {
            if (matcher.group("word") != null) {
                parts.add(new Word(matcher.group()));
            } else if (matcher.group("punct") != null) {
                parts.add(new PunctuationMark(matcher.group()));
            } else {
                parts.add(new Symbol(matcher.group().codePointAt(0)));
            }
        }
        return new Lexeme(parts);
    }
}
