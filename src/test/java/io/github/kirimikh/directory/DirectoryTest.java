package io.github.kirimikh.directory;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import io.github.kirimikh.directory.entity.Directory;

class DirectoryTest {
    @Test
    void storesMetadataAndLinksInnerObjectsToTheirDirectory() {
        Directory directory = new Directory(" documents ");
        Directory.FileEntry notes = directory.addFile("notes.txt", 42, true);
        assertEquals("documents", directory.getPath());
        assertEquals("notes.txt", notes.getName());
        assertEquals(42, notes.getSizeBytes());
        assertTrue(notes.isReadOnly());
        assertEquals("documents/notes.txt", notes.getFullPath());
        assertEquals("documents/notes.txt (42 bytes, readOnly=true)",
                notes.toString());
        assertEquals(List.of(notes), directory.getFiles());
        assertThrows(UnsupportedOperationException.class,
                () -> directory.getFiles().clear());
        Directory other = new Directory("backup");
        assertEquals("backup/notes.txt",
                other.addFile("notes.txt", 0, false).getFullPath());
        assertFalse(other.getFiles().getFirst().isReadOnly());
        assertEquals(0, other.getFiles().getFirst().getSizeBytes());
        directory.addFile("large.bin", Long.MAX_VALUE, false);
        assertEquals(2, directory.getFiles().size());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " " })
    void rejectsBlankDirectoryPath(String path) {
        assertThrows(IllegalArgumentException.class, () -> new Directory(path));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", ".", "..", "folder/file", "folder\\file" })
    void rejectsInvalidFileNames(String name) {
        Directory directory = new Directory("documents");
        assertThrows(IllegalArgumentException.class,
                () -> directory.addFile(name, 1, false));
        assertTrue(directory.getFiles().isEmpty());
    }

    @Test
    void rejectsNegativeSizesAndDuplicatesWithoutChangingFiles() {
        Directory directory = new Directory("documents");
        assertThrows(IllegalArgumentException.class,
                () -> directory.addFile("bad.txt", -1, false));
        directory.addFile("notes.txt", 1, false);
        assertThrows(IllegalArgumentException.class,
                () -> directory.addFile("notes.txt", 2, false));
        assertEquals(1, directory.getFiles().size());
    }

    @Test
    void demonstratesAnonymousComparator() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
