package io.github.kirimikh.textbook.service;

import java.util.List;
import java.util.stream.Collectors;
import io.github.kirimikh.textbook.comparator.WordLetterComparator;
import io.github.kirimikh.textbook.entity.Text;
import io.github.kirimikh.textbook.entity.Word;

public final class TextSortingService {
    public List<Word> sortWords(Text text, int letter) {
        return text.getWords().stream().sorted(new WordLetterComparator(letter))
                .toList();
    }

    public String formatSortedWords(Text text, int letter) {
        return sortWords(text, letter).stream().map(Word::getText)
                .collect(Collectors.joining(" "));
    }
}
