package io.github.kirimikh.textbook.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class TextFileWriter {
    private static final Logger LOGGER = LogManager
            .getLogger(TextFileWriter.class);

    public void write(Path path, String text) throws IOException {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            Files.writeString(path, text, StandardCharsets.UTF_8);
            LOGGER.info("Результат записан в {}", path);
        } catch (IOException exception) {
            LOGGER.error("Cannot write {}", path, exception);
            throw exception;
        }
    }
}
