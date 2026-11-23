package io.github.kirimikh.textbook.entity;

import java.util.List;
import java.util.stream.Collectors;

/** A whitespace-delimited token: a word, its punctuation, or a code token. */
public record Lexeme(List<TextComponent> parts) implements TextComponent {
    public Lexeme {
        parts = List.copyOf(parts);
    }

    public List<Word> getWords() {
        return parts.stream().filter(Word.class::isInstance)
                .map(Word.class::cast).toList();
    }

    @Override
    public String getText() {
        return parts.stream().map(TextComponent::getText)
                .collect(Collectors.joining());
    }
}
