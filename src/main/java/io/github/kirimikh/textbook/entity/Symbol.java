package io.github.kirimikh.textbook.entity;

public record Symbol(int codePoint) implements TextComponent {
    public Symbol {
        if (!Character.isValidCodePoint(codePoint)) {
            throw new IllegalArgumentException("Invalid Unicode code point");
        }
    }

    @Override
    public String getText() {
        return Character.toString(codePoint);
    }
}
