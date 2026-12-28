package vulqon.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import vulqon.internal.core.ProcessDefinition;
import vulqon.internal.core.elements.ProcessElement;
import vulqon.internal.core.elements.StartElement;
import vulqon.internal.drawio.DrawioParser;
import vulqon.internal.drawio.DrawioProcessMapper;
import vulqon.api.exceptions.ProcessDefinitionException;
import vulqon.api.exceptions.ProcessExecutionException;
import vulqon.spi.ProcessTaskResolver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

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
        assertThrows(ProcessDefinitionException.class, () -> registry.loadDirectory(file));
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

    @Test
    void startProcessInstance_shouldExecuteLinkedProcess_whenProcessElementIsReached(@TempDir Path directory)
            throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("processes.drawio"));
        var sourceDiagram = diagram("source-process", "Source");
        var targetDiagram = diagram("-cJNidSGVdsFJDWswdg3", "Target");
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(sourceDiagram, targetDiagram));

        var sourceStart = mock(StartElement.class);
        var processElement = ProcessElement.builder()
                .id("call-target")
                .link("data:page/id,-cJNidSGVdsFJDWswdg3")
                .build();
        var targetStart = mock(StartElement.class);
        var sourceProcess = new ProcessDefinition("source-process", "Source", List.of(sourceStart, processElement));
        var targetProcess = new ProcessDefinition(
                "-cJNidSGVdsFJDWswdg3", "Target", List.of(targetStart));
        when(mapper.toProcessDefinition(sourceDiagram)).thenReturn(sourceProcess);
        when(mapper.toProcessDefinition(targetDiagram)).thenReturn(targetProcess);
        when(sourceStart.getNext(any(ProcessDefinition.class), any(ProcessContext.class)))
                .thenReturn(Optional.of(processElement));
        when(targetStart.getNext(any(ProcessDefinition.class), any(ProcessContext.class)))
                .thenReturn(Optional.empty());
        var context = new ProcessContext();
        registry.loadDirectory(directory);

        // Act
        registry.startProcessInstanceById("source-process", context);

        // Assert
        verify(targetStart).executeWithTaskResolver(
                eq(context), eq(registry), any(ProcessTaskResolver.class));
    }

    @Test
    void startProcessInstanceByName_shouldStartProcessWithMatchingName(@TempDir Path directory)
            throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("process.drawio"));
        var processDiagram = diagram("process-id", "Named Process");
        var startElement = mock(StartElement.class);
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(processDiagram));
        when(mapper.toProcessDefinition(processDiagram))
                .thenReturn(new ProcessDefinition("process-id", "Named Process", List.of(startElement)));
        when(startElement.getNext(any(ProcessDefinition.class), any(ProcessContext.class)))
                .thenReturn(Optional.empty());
        var context = new ProcessContext();
        registry.loadDirectory(directory);

        // Act
        registry.startProcessInstanceByName("Named Process", context);

        // Assert
        verify(startElement).executeWithTaskResolver(
                eq(context), eq(registry), any(ProcessTaskResolver.class));
    }

    @Test
    void callProcess_shouldSetInputAndReturnTypedResult(@TempDir Path directory) throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("process.drawio"));
        var processDiagram = diagram("process-id", "Named Process");
        var startElement = mock(StartElement.class);
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(processDiagram));
        when(mapper.toProcessDefinition(processDiagram))
                .thenReturn(new ProcessDefinition("process-id", "Named Process", List.of(startElement)));
        when(startElement.getNext(any(ProcessDefinition.class), any(ProcessContext.class)))
                .thenReturn(Optional.empty());
        doAnswer(invocation -> {
            var context = invocation.<ProcessContext>getArgument(0);
            var input = context.getVariable("input", Integer.class);
            context.setVariable("result", input + 1);
            return null;
        }).when(startElement).executeWithTaskResolver(
                any(ProcessContext.class), eq(registry), any(ProcessTaskResolver.class));
        registry.loadDirectory(directory);

        // Act
        var result = registry.callProcess("Named Process")
                .withContextVar("input", 41)
                .andReturn("result", Integer.class);

        // Assert
        assertEquals(42, result);
    }

    @Test
    void startProcessInstanceByName_shouldRejectUnknownName() {
        // Arrange
        var context = new ProcessContext();

        // Act
        var exception = assertThrows(
                ProcessExecutionException.class,
                () -> registry.startProcessInstanceByName("missing-process", context));

        // Assert
        assertEquals("No process with name 'missing-process' is loaded", exception.getMessage());
    }

    @Test
    void startProcessInstanceByName_shouldRejectAmbiguousName(@TempDir Path directory) throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("duplicate-names.drawio"));
        var firstDiagram = diagram("first-id", "Duplicate");
        var secondDiagram = diagram("second-id", "Duplicate");
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(firstDiagram, secondDiagram));
        when(mapper.toProcessDefinition(firstDiagram))
                .thenReturn(new ProcessDefinition("first-id", "Duplicate", List.of()));
        when(mapper.toProcessDefinition(secondDiagram))
                .thenReturn(new ProcessDefinition("second-id", "Duplicate", List.of()));
        registry.loadDirectory(directory);

        // Act
        var exception = assertThrows(
                ProcessExecutionException.class,
                () -> registry.startProcessInstanceByName("Duplicate", new ProcessContext()));

        // Assert
        assertEquals("Multiple processes with name 'Duplicate' are loaded", exception.getMessage());
    }

    @Test
    void loadDirectory_shouldRejectDuplicateProcessId(@TempDir Path directory) throws IOException {
        // Arrange
        var drawioFile = Files.createFile(directory.resolve("duplicate.drawio"));
        var firstDiagram = diagram("duplicate-id", "First");
        var secondDiagram = diagram("duplicate-id", "Second");
        when(parser.parse(drawioFile)).thenReturn(mxfileWith(firstDiagram, secondDiagram));
        when(mapper.toProcessDefinition(firstDiagram))
                .thenReturn(new ProcessDefinition("duplicate-id", "First", List.of()));
        when(mapper.toProcessDefinition(secondDiagram))
                .thenReturn(new ProcessDefinition("duplicate-id", "Second", List.of()));

        // Act
        var exception = assertThrows(
                ProcessDefinitionException.class,
                () -> registry.loadDirectory(directory));

        // Assert
        assertTrue(exception.getMessage().contains("duplicate-id"));
        assertTrue(exception.getMessage().contains(drawioFile.toString()));
    }

    @Test
    void startProcessInstance_shouldRejectUnknownProcessId() {
        // Arrange
        var context = new ProcessContext();

        // Act
        var exception = assertThrows(
                ProcessExecutionException.class,
                () -> registry.startProcessInstanceById("missing-process", context));

        // Assert
        assertEquals(
                "No process with ID 'missing-process' is loaded",
                exception.getMessage());
    }
}
