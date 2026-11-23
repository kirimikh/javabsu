/* Лабораторная работа 8, вариант 9 в разделах А и C.
 * А9: определить, сколько раз повторяется каждое слово текста.
 * C9: выровнять текст по левому краю, разбивая его на строки заданной
 * максимальной длины. Слово, не помещающееся в строку, перенести.
 * Решить обе задачи методами String и средствами Stream.
 * Обязательно использовать регулярные выражения.
 */
package io.github.kirimikh.texttasks;

import java.io.IOException;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.kirimikh.texttasks.io.TextFileReader;
import io.github.kirimikh.texttasks.service.LeftAlignFormatter;
import io.github.kirimikh.texttasks.service.WordCounter;

/**
 * Lab 8, tasks A9 and C9: String and Stream solutions with regular expressions.
 */
public final class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 2) {
            throw new IllegalArgumentException(
                    "Usage: Main [input.txt [lineWidth]]");
        }
        Path input = Path.of(args.length == 0 ? "data/input.txt" : args[0]);
        int width = args.length == 2 ? Integer.parseInt(args[1]) : 40;
        String text = new TextFileReader().read(input);
        WordCounter counter = new WordCounter();
        LeftAlignFormatter formatter = new LeftAlignFormatter();
        LOGGER.info("A9, String: {}", counter.countUsingString(text));
        LOGGER.info("A9, Stream: {}", counter.countUsingStream(text));
        LOGGER.info("C9, String (ширина {}):\n{}", width,
                formatter.formatUsingString(text, width));
        LOGGER.info("C9, Stream (ширина {}):\n{}", width,
                formatter.formatUsingStream(text, width));
    }
}
