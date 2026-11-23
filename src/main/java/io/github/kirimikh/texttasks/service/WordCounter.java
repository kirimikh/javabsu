package io.github.kirimikh.texttasks.service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * A9: count words ignoring case; punctuation and digits are word separators.
 */
public final class WordCounter {
    private static final String SEPARATORS = "[^\\p{L}\\p{M}]+";

    public Map<String, Long> countUsingString(String text) {
        Map<String, Long> counts = new TreeMap<>();
        for (String word : text.toLowerCase(Locale.ROOT).split(SEPARATORS)) {
            if (!word.isEmpty()) {
                counts.merge(word, 1L, Long::sum);
            }
        }
        return counts;
    }

    public Map<String, Long> countUsingStream(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split(SEPARATORS))
                .filter(word -> !word.isEmpty()).collect(Collectors.groupingBy(
                        word -> word, TreeMap::new, Collectors.counting()));
    }
}
