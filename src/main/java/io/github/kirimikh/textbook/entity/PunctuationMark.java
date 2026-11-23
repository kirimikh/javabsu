package io.github.kirimikh.textbook.entity;

public record PunctuationMark(String text) implements TextComponent {
    public PunctuationMark {
        if (text == null || !text.matches("[\\p{P}\\p{S}]")) {
            throw new IllegalArgumentException(
                    "Expected one punctuation mark or symbol");
        }
    }

    @Override
    public String getText() {
        return text;
    }
}
