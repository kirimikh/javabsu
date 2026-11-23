package io.github.kirimikh.textbook.entity;

import java.util.List;
import java.util.stream.Collectors;

public final class Word implements TextComponent {
    private final List<Symbol> symbols;

    public Word(String text) {
        if (text == null || !text.matches("[\\p{L}\\p{M}]+")) {
            throw new IllegalArgumentException("A word must contain letters");
        }
        symbols = text.codePoints().mapToObj(Symbol::new).toList();
    }

    public List<Symbol> getSymbols() {
        return symbols;
    }

    public long countLetter(int letter) {
        int normalized = Character.toLowerCase(letter);
        return symbols.stream().filter(symbol -> Character
                .toLowerCase(symbol.codePoint()) == normalized).count();
    }

    @Override
    public String getText() {
        return symbols.stream().map(Symbol::getText)
                .collect(Collectors.joining());
    }
}
