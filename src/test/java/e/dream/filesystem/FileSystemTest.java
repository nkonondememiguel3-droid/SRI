package e.dream.filesystem;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileSystemTest {

    @Test
    void check_locationTest() {

        FileSystem file_system = new FileSystem("/home/uncle-d/dev/dart/cli");

        assertTrue(file_system.check_location());
    }
}