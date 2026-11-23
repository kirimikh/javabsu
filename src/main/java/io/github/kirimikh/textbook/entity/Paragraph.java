package io.github.kirimikh.textbook.entity;

import java.util.List;
import java.util.stream.Collectors;

public record Paragraph(List<Sentence> sentences) implements TextComponent {
    public Paragraph {
        sentences = List.copyOf(sentences);
    }

    public List<Word> getWords() {
        return sentences.stream()
                .flatMap(component -> component.getWords().stream()).toList();
    }

    @Override
    public String getText() {
        return sentences.stream().map(TextComponent::getText)
                .collect(Collectors.joining(" "));
    }
}
