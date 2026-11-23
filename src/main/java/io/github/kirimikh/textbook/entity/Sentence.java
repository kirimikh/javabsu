package io.github.kirimikh.textbook.entity;

import java.util.List;
import java.util.stream.Collectors;

public record Sentence(List<Lexeme> lexemes) implements TextComponent {
    public Sentence {
        lexemes = List.copyOf(lexemes);
    }

    public List<Word> getWords() {
        return lexemes.stream()
                .flatMap(component -> component.getWords().stream()).toList();
    }

    @Override
    public String getText() {
        return lexemes.stream().map(TextComponent::getText)
                .collect(Collectors.joining(" "));
    }
}
