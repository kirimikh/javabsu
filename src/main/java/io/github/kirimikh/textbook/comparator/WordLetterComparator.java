package io.github.kirimikh.textbook.comparator;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import io.github.kirimikh.textbook.entity.Word;

/** Compare letter frequency first, then alphabetical order ignoring case. */
public final class WordLetterComparator implements Comparator<Word> {
    private final int letter;
    private final Collator alphabet = Collator
            .getInstance(Locale.forLanguageTag("ru"));

    public WordLetterComparator(int letter) {
        if (!Character.isLetter(letter)) {
            throw new IllegalArgumentException("Expected a letter");
        }
        this.letter = letter;
        alphabet.setStrength(Collator.SECONDARY);
    }

    @Override
    public int compare(Word first, Word second) {
        int frequency = Long.compare(first.countLetter(letter),
                second.countLetter(letter));
        if (frequency != 0) {
            return frequency;
        }
        return alphabet.compare(first.getText(), second.getText());
    }
}
