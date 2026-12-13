package vulqon.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vulqon.internal.core.ProcessDefinition;
import vulqon.internal.drawio.DrawioParser;
import vulqon.internal.drawio.DrawioProcessMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static vulqon.testutil.DrawioTestData.diagram;
import static vulqon.testutil.DrawioTestData.mxfileWith;

class ProcessRegistryTest {
    private DrawioParser parser;
    private DrawioProcessMapper mapper;
    private ProcessRegistry registry;

    @BeforeEach
    void setUpRegistry() {
        parser = mock(DrawioParser.class);
        mapper = mock(DrawioProcessMapper.class);
        registry = new ProcessRegistry(parser, mapper);
    }

    @Test
    void loadDirectory_shouldLoadDrawioDiagrams_whenDirectoryContainsDrawioFiles(@TempDir Path directory) throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("process.drawio"));
        Files.createFile(directory.resolve("ignored.xml"));
        var firstDiagram = diagram("process-1", "Approval");
        var secondDiagram = diagram("process-2", "Review");
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(firstDiagram, secondDiagram));
        when(mapper.toProcessDefinition(firstDiagram))
                .thenReturn(new ProcessDefinition("process-1", "Approval", List.of()));
        when(mapper.toProcessDefinition(secondDiagram))
                .thenReturn(new ProcessDefinition("process-2", "Review", List.of()));

        // Act
        registry.loadDirectory(directory);

        // Assert
        verify(parser).parse(drawioFile);
        verifyNoMoreInteractions(parser);
        verify(mapper).toProcessDefinition(firstDiagram);
        verify(mapper).toProcessDefinition(secondDiagram);
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void loadDirectory_shouldThrow_whenPathIsNotDirectory(@TempDir Path directory) throws IOException {
        // Arrange
        var file = Files.createFile(directory.resolve("not-a-directory"));

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> registry.loadDirectory(file));
    }

    @Test
    void loadDirectory_shouldThrow_whenDiagramHasNoId(@TempDir Path directory) throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("missing-id.drawio"));
        var invalidDiagram = diagram(null, "Approval");
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(invalidDiagram));
        when(mapper.toProcessDefinition(invalidDiagram))
                .thenThrow(new IllegalArgumentException("Draw.io diagram does not contain a valid process ID"));

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> registry.loadDirectory(directory));
    }
}
