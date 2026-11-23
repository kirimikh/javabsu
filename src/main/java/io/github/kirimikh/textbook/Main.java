/* Лабораторная работа 9, вариант 9.
 * Прочитать текст учебника по программированию из файла, разобрать
 * на символы, слова, лексемы, предложения и абзацы.
 * Слова сортировать по возрастанию количества заданной буквы,
 * при равенстве — по алфавиту. Результат записать в текстовый файл.
 * Табуляции и последовательности пробелов заменять одним пробелом.
 */
package io.github.kirimikh.textbook;

import java.io.IOException;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.kirimikh.textbook.entity.Text;
import io.github.kirimikh.textbook.io.TextFileReader;
import io.github.kirimikh.textbook.io.TextFileWriter;
import io.github.kirimikh.textbook.parser.TextParser;
import io.github.kirimikh.textbook.service.TextSortingService;

/**
 * Lab 9, task 9: parse a textbook into objects, sort words, and write a file.
 */
public final class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 0 && args.length != 3) {
            throw new IllegalArgumentException(
                    "Usage: Main [input.txt output.txt letter]");
        }
        Path input = Path.of(args.length == 0 ? "data/input.txt" : args[0]);
        Path output = Path.of(args.length == 0 ? "output/result.txt" : args[1]);
        String letter = args.length == 0 ? "а" : args[2];
        if (letter.codePointCount(0, letter.length()) != 1) {
            throw new IllegalArgumentException("Expected exactly one letter");
        }
        String source = new TextFileReader().read(input);
        Text text = new TextParser().parse(source);
        String result = new TextSortingService().formatSortedWords(text,
                letter.codePointAt(0));
        new TextFileWriter().write(output, result);
        LOGGER.info("Абзацев: {}, слов: {}", text.paragraphs().size(),
                text.getWords().size());
        LOGGER.info("Слова по возрастанию количества буквы '{}': {}", letter,
                result);
    }
}
