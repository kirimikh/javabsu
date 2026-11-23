package io.github.kirimikh.texttasks.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * C9: wrap whole words, separating words by one space and lines by a newline.
 */
public final class LeftAlignFormatter {
    private static final Pattern WORD = Pattern.compile("(?U)\\S+");

    private void validateWidth(int width) {
        if (width <= 0) {
            throw new IllegalArgumentException("Line width must be positive");
        }
    }

    private void validateWord(String word, int width) {
        if (word.codePointCount(0, word.length()) > width) {
            throw new IllegalArgumentException(
                    "Word exceeds line width: " + word);
        }
    }

    public String formatUsingString(String text, int width) {
        validateWidth(width);
        StringBuilder result = new StringBuilder();
        int lineLength = 0;
        for (String word : text.strip().split("(?U)\\s+")) {
            if (word.isEmpty()) {
                continue;
            }
            validateWord(word, width);
            int wordLength = word.codePointCount(0, word.length());
            if (lineLength > 0) {
                if (lineLength + 1 + wordLength > width) {
                    result.append('\n');
                    lineLength = 0;
                } else {
                    result.append(' ');
                    lineLength++;
                }
            }
            result.append(word);
            lineLength += wordLength;
        }
        return result.toString();
    }

    public String formatUsingStream(String text, int width) {
        validateWidth(width);
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        WORD.matcher(text).results().map(MatchResult::group).forEach(word -> {
            validateWord(word, width);
            int currentLength = current.codePointCount(0, current.length());
            int wordLength = word.codePointCount(0, word.length());
            if (!current.isEmpty() && currentLength + 1 + wordLength > width) {
                lines.add(current.toString());
                current.setLength(0);
            }
            if (!current.isEmpty()) {
                current.append(' ');
            }
            current.append(word);
        });
        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines.stream().collect(Collectors.joining("\n"));
    }
}
