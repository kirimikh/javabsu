package io.github.kirimikh.textbook.entity;

import java.util.List;
import java.util.stream.Collectors;

public record Text(List<Paragraph> paragraphs) implements TextComponent {
    public Text {
        paragraphs = List.copyOf(paragraphs);
    }

    public List<Word> getWords() {
        return paragraphs.stream()
                .flatMap(component -> component.getWords().stream()).toList();
    }

    @Override
    public String getText() {
        return paragraphs.stream().map(TextComponent::getText)
                .collect(Collectors.joining("\n"));
    }
}
