/*
 * Лабораторная работа № 8. Вариант 9 в разделах А и C.
 *
 * Решить поставленные задачи: 1) используя методы класса String; 2) используя
 * возможности интерфейса Stream. Обязательно использовать регулярные
 * выражения!
 *
 * А9. Определить, сколько раз повторяется в тексте каждое слово, которое
 * встречается в нем.
 *
 * C9. Осуществить форматирование заданного текста с выравниванием по левому
 * краю. Программа должна разбивать текст на строки с длиной, не превосходящей
 * заданного количества символов. Если очередное слово не помещается в текущей
 * строке, его необходимо переносить на следующую.
 */
package io.github.kirimikh.texttasks;

import java.io.IOException;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.kirimikh.texttasks.io.TextFileReader;
import io.github.kirimikh.texttasks.service.LeftAlignFormatter;
import io.github.kirimikh.texttasks.service.WordCounter;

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
