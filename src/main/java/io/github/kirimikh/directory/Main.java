/* Лабораторная работа 5, вариант 9.
 * Создать класс Директория с внутренним классом, с помощью объектов
 * которого можно хранить информацию о файлах.
 * Использовать внутренний класс и продемонстрировать анонимный класс.
 */
package io.github.kirimikh.directory;

import java.util.Comparator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.kirimikh.directory.entity.Directory;

/**
 * Lab 5, variant 9: an inner class and an anonymous Comparator implementation.
 */
public final class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        Directory directory = new Directory("documents");
        directory.addFile("notes.txt", 1200, false);
        directory.addFile("manual.pdf", 24000, true);
        directory.addFile("empty.txt", 0, false);

        Comparator<Directory.FileEntry> bySize = new Comparator<>() {
            @Override
            public int compare(Directory.FileEntry first,
                    Directory.FileEntry second) {
                return Long.compare(first.getSizeBytes(),
                        second.getSizeBytes());
            }
        };
        LOGGER.info("Директория: {}", directory.getPath());
        LOGGER.info("Файлы по возрастанию размера:");
        directory.getFiles().stream().sorted(bySize)
                .forEach(file -> LOGGER.info("{}", file));
    }
}
