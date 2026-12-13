package vulqon.internal.drawio;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vulqon.api.exceptions.DrawioImportException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DrawioParserTest {
    private static DrawioParser parser;

    @BeforeAll
    static void setUpParser() {
        parser = new DrawioParser();
    }

    @Test
    void parse_shouldReturnMxfileWithDiagrams_whenXmlIsValid(@TempDir Path directory) throws IOException {
        // Arrange
        var file = directory.resolve("process.drawio");
        Files.writeString(file, """
                <mxfile>
                    <diagram id="process-1" name="Approval"/>
                </mxfile>
                """);

        // Act
        var result = parser.parse(file);

        // Assert
        assertEquals(1, result.getDiagram().size());
        assertEquals("process-1", result.getDiagram().getFirst().getId());
        assertEquals("Approval", result.getDiagram().getFirst().getName());
    }

    @Test
    void parse_shouldThrow_whenPathIsNull() {
        // Act
        // Assert
        assertThrows(NullPointerException.class, () -> parser.parse(null));
    }

    @Test
    void parse_shouldThrow_whenXmlHasUnexpectedRoot(@TempDir Path directory) throws IOException {
        // Arrange
        var file = directory.resolve("invalid.drawio");
        Files.writeString(file, "<notMxfile/>");

        // Act
        // Assert
        var exception = assertThrows(DrawioImportException.class, () -> parser.parse(file));
        assertTrue(exception.getMessage().contains("Draw.io"));
        assertTrue(exception.getMessage().contains("invalid.drawio"));
    }
}
