package io.github.kirimikh.directory.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Lab 5, task 9: a directory stores metadata through a non-static inner class.
 */
public final class Directory {
    private final String path;
    private final List<FileEntry> files = new ArrayList<>();

    public Directory(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException(
                    "Directory path must not be blank");
        }
        this.path = path.strip();
    }

    public String getPath() {
        return path;
    }

    public FileEntry addFile(String name, long sizeBytes, boolean readOnly) {
        if (name == null || name.isBlank() || name.contains("/")
                || name.contains("\\") || name.equals(".")
                || name.equals("..")) {
            throw new IllegalArgumentException(
                    "Expected a file name without a path");
        }
        if (sizeBytes < 0) {
            throw new IllegalArgumentException(
                    "File size must not be negative");
        }
        if (files.stream().anyMatch(file -> file.getName().equals(name))) {
            throw new IllegalArgumentException("Duplicate file name: " + name);
        }
        FileEntry file = new FileEntry(name, sizeBytes, readOnly);
        files.add(file);
        return file;
    }

    public List<FileEntry> getFiles() {
        return List.copyOf(files);
    }

    public final class FileEntry {
        private final String name;
        private final long sizeBytes;
        private final boolean readOnly;

        private FileEntry(String name, long sizeBytes, boolean readOnly) {
            this.name = name;
            this.sizeBytes = sizeBytes;
            this.readOnly = readOnly;
        }

        public String getName() {
            return name;
        }

        public long getSizeBytes() {
            return sizeBytes;
        }

        public boolean isReadOnly() {
            return readOnly;
        }

        public String getFullPath() {
            return java.nio.file.Path.of(Directory.this.path, name).toString();
        }

        @Override
        public String toString() {
            return "%s (%d bytes, readOnly=%s)".formatted(getFullPath(),
                    sizeBytes, readOnly);
        }
    }
}
