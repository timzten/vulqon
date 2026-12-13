package vulqon.internal.core.elements;

import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.ProcessTask;
import vulqon.api.Task;
import vulqon.internal.core.ProcessDefinition;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskElementTest {
    @Task
    public static class RecordingTask implements ProcessTask {
        private static ProcessContext context;

        @Override
        public void execute(ProcessContext context) {
            RecordingTask.context = context;
        }

        @Test
        void execute_shouldResolveRegisteredSimpleTaskName() {
            // Arrange
            var registry = ProcessRegistry.createDefault();
            var taskElement = TaskElement.builder()
                    .id("task-1")
                    .className("RecordingTask")
                    .build();
            var context = new ProcessContext();

            // Act
            taskElement.execute(context, registry);

            // Assert
            assertSame(context, RecordingTask.context);
        }
    }

    @Test
    void execute_shouldAddJsonDataToContextBeforeRunningTask() {
        // Arrange
        var context = new ProcessContext();
        context.setVariable("existing", "original");
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className(RecordingTask.class.getName())
                .data("{\"name\":\"Ada\",\"settings\":{\"enabled\":true},\"existing\":\"configured\"}")
                .build();

        // Act
        taskElement.execute(context, null);

        // Assert
        assertSame(context, RecordingTask.context);
        assertEquals("Ada", context.getVariable("name"));
        assertEquals(Map.of("enabled", true), context.getVariable("settings"));
        assertEquals("configured", context.getVariable("existing"));
    }

    @Test
    void execute_shouldFail_whenDataIsNotAJsonObject() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className(RecordingTask.class.getName())
                .data("[1, 2]")
                .build();
        var context = new ProcessContext();

        // Act
        var exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskElement.execute(context, null));

        // Assert
        assertEquals("Data for task element 'task-1' must be a JSON object", exception.getMessage());
        assertTrue(context.getVariables().isEmpty());
    }

    @Test
    void execute_shouldFail_whenClassNameIsNull() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className(null)
                .build();

        // Act
        var exception = assertThrows(
                IllegalStateException.class,
                () -> taskElement.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Task element 'task-1' has no class name configured", exception.getMessage());
    }

    @Test
    void execute_shouldFail_whenClassNameIsBlank() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className("   ")
                .build();

        // Act
        var exception = assertThrows(
                IllegalStateException.class,
                () -> taskElement.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Task element 'task-1' has no class name configured", exception.getMessage());
    }

    @Test
    void execute_shouldFail_whenConfiguredClassDoesNotImplementProcessTask() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className(String.class.getName())
                .build();

        // Act
        var exception = assertThrows(
                IllegalStateException.class,
                () -> taskElement.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Could not create task class '" + String.class.getName() + "'", exception.getMessage());
        assertInstanceOf(ClassCastException.class, exception.getCause());
    }

    @Test
    void execute_shouldFail_whenConfiguredClassDoesNotExist() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className("missing.Task")
                .build();

        // Act
        var exception = assertThrows(
                IllegalStateException.class,
                () -> taskElement.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Could not create task class 'missing.Task'", exception.getMessage());
        assertInstanceOf(ClassNotFoundException.class, exception.getCause());
    }

    @Test
    void getNext_shouldReturnConnectedElement_whenConnectionExists() {
        // Arrange
        var task = TaskElement.builder()
                .id("task-1")
                .build();
        var connection = ConnectionElement.builder()
                .source("task-1")
                .target("task-2")
                .build();
        var nextTask = TaskElement.builder()
                .id("task-2")
                .build();
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(task, connection, nextTask));

        // Act
        var next = task.getNext(process, new ProcessContext());

        // Assert
        assertTrue(next.isPresent());
        assertSame(nextTask, next.orElseThrow());
    }

    @Test
    void getNext_shouldReturnEmpty_whenConnectionDoesNotExist() {
        // Arrange
        var task = TaskElement.builder()
                .id("task-1")
                .build();
        var process = new ProcessDefinition("process-1", "Test", List.of(task));

        // Act
        var next = task.getNext(process, new ProcessContext());

        // Assert
        assertTrue(next.isEmpty());
    }
}
