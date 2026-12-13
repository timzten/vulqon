package vulqon.internal.core;

import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.internal.core.elements.BaseElement;
import vulqon.internal.core.elements.ConnectionElement;
import vulqon.internal.core.elements.StartElement;
import vulqon.internal.core.elements.TaskElement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProcessDefinitionTest {
    @Test
    void startElement_shouldResolveNextElement_whenConnectionExists() {
        // Arrange
        var start = StartElement.builder()
                .id("start-1")
                .build();
        var task = TaskElement.builder()
                .id("task-1")
                .build();
        var connection = ConnectionElement.builder()
                .source("start-1")
                .target("task-1")
                .build();
        var process = new ProcessDefinition("process-1", "Test", List.of(start, connection, task));

        // Act
        var next = start.getNext(process, new ProcessContext());

        // Assert
        assertSame(task, next.orElseThrow());
    }

    @Test
    void getNextElementBySourceId_shouldReturnEmpty_whenMatchingConnectionDoesNotExist() {
        // Arrange
        var process = new ProcessDefinition("process-1", "Test", List.of());

        // Act
        var next = process.getNextElementBySourceId("missing-id");

        // Assert
        assertTrue(next.isEmpty());
    }

    @Test
    void getStartElement_shouldReturnFirstStartElement() {
        // Arrange
        var task = TaskElement.builder().id("task-1").build();
        var firstStart = StartElement.builder().id("start-1").build();
        var secondStart = StartElement.builder().id("start-2").build();
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(task, firstStart, secondStart));

        // Act
        var start = process.getStartElement();

        // Assert
        assertTrue(start.isPresent());
        assertSame(firstStart, start.orElseThrow());
    }

    @Test
    void getStartElement_shouldReturnEmpty_whenNoStartElementExists() {
        // Arrange
        var task = TaskElement.builder().id("task-1").build();
        var process = new ProcessDefinition("process-1", "Test", List.of(task));

        // Act
        var start = process.getStartElement();

        // Assert
        assertTrue(start.isEmpty());
    }

    @Test
    void getNextElementBySourceId_shouldReturnTarget_whenMatchingConnectionExists() {
        // Arrange
        var task = TaskElement.builder().id("task-1").build();
        var connection = ConnectionElement.builder()
                .source("start-1")
                .target("task-1")
                .build();
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(connection, task));

        // Act
        var next = process.getNextElementBySourceId("start-1");

        // Assert
        assertTrue(next.isPresent());
        assertSame(task, next.orElseThrow());
    }

    @Test
    void getNextElementBySourceId_shouldReturnEmpty_whenTargetElementDoesNotExist() {
        // Arrange
        var connection = ConnectionElement.builder()
                .source("start-1")
                .target("missing-task")
                .build();
        var process = new ProcessDefinition("process-1", "Test", List.of(connection));

        // Act
        var next = process.getNextElementBySourceId("start-1");

        // Assert
        assertTrue(next.isEmpty());
    }

    @Test
    void getNextElementBySourceId_shouldIgnoreConnection_whenTargetIsNull() {
        // Arrange
        var task = TaskElement.builder().id("task-1").build();
        var connectionWithoutTarget = ConnectionElement.builder()
                .source("start-1")
                .target(null)
                .build();
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(connectionWithoutTarget, task));

        // Act
        var next = process.getNextElementBySourceId("start-1");

        // Assert
        assertTrue(next.isEmpty());
    }

    @Test
    void getNextElementBySourceId_shouldReturnFirstMatchingTarget() {
        // Arrange
        var firstTask = TaskElement.builder().id("task-1").build();
        var duplicateTask = TaskElement.builder().id("task-1").build();
        var firstConnection = ConnectionElement.builder()
                .source("start-1")
                .target("task-1")
                .build();
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(firstConnection, firstTask, duplicateTask));

        // Act
        var next = process.getNextElementBySourceId("start-1");

        // Assert
        assertSame(firstTask, next.orElseThrow());
    }

    @Test
    void processDefinition_shouldExposeRecordValues() {
        // Arrange
        var task = TaskElement.builder().id("task-1").build();
        List<BaseElement> elements = List.of(task);

        // Act
        var process = new ProcessDefinition("process-1", "Test Process", elements);

        // Assert
        assertEquals("process-1", process.id());
        assertEquals("Test Process", process.name());
        assertSame(elements, process.elements());
    }
}
