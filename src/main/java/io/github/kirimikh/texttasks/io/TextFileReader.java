package io.github.kirimikh.texttasks.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class TextFileReader {
    private static final Logger LOGGER = LogManager
            .getLogger(TextFileReader.class);

    public String read(Path path) throws IOException {
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            LOGGER.debug("Read text from {}", path);
            return text;
        } catch (IOException exception) {
            LOGGER.error("Cannot read {}", path, exception);
            throw exception;
        }
    }
}
