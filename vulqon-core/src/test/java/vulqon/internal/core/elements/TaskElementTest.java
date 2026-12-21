package vulqon.internal.core.elements;

import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.api.exceptions.TaskExecutionException;
import vulqon.api.exceptions.TaskResolutionException;
import vulqon.internal.core.ProcessDefinition;
import vulqon.api.interfaces.ProcessTask;
import vulqon.spi.ProcessTaskResolver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskElementTest {
    public static class SuccessfulTask implements ProcessTask {
        public static ProcessContext receivedContext;

        @Override
        public void execute(ProcessContext context) {
            receivedContext = context;
        }
    }

    public static class FailingTask implements ProcessTask {
        @Override
        public void execute(ProcessContext context) {
            throw new IllegalArgumentException("Task input is invalid");
        }
    }

    @Test
    void execute_shouldResolveTaskUsingRegistryResolver() {
        // Arrange
        ProcessTaskResolver taskResolver = identifier -> {
            assertEquals("springTask", identifier);
            return context -> context.setVariable("resolved", true);
        };
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className("springTask")
                .build();
        var context = new ProcessContext();

        // Act
        taskElement.executeWithTaskResolver(context, null, taskResolver);

        // Assert
        assertEquals(true, context.getVariable("resolved"));
    }

    @Test
    void execute_shouldClassifyResolverFailuresAsTaskResolutionFailures() {
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className("missingTask")
                .build();
        ProcessTaskResolver taskResolver = identifier -> {
            throw new IllegalArgumentException("Unknown task");
        };

        var exception = assertThrows(
                TaskResolutionException.class,
                () -> taskElement.executeWithTaskResolver(new ProcessContext(), null, taskResolver));

        assertEquals(
                "Could not resolve task 'missingTask' for element 'task-1'",
                exception.getMessage());
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
    }

    @Test
    void execute_shouldExecuteTaskWithoutFailure() {
        // Arrange
        var context = new ProcessContext();
        SuccessfulTask.receivedContext = null;
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className(SuccessfulTask.class.getName())
                .build();

        // Act
        taskElement.execute(context, null);

        // Assert
        assertSame(context, SuccessfulTask.receivedContext);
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
                TaskExecutionException.class,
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
                TaskExecutionException.class,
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
                TaskExecutionException.class,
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
                TaskExecutionException.class,
                () -> taskElement.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Could not create task class 'missing.Task'", exception.getMessage());
        assertInstanceOf(ClassNotFoundException.class, exception.getCause());
    }

    @Test
    void execute_shouldFail_whenClassNameDoesNotIncludePackage() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className("SuccessfulTask")
                .build();

        // Act
        var exception = assertThrows(
                TaskExecutionException.class,
                () -> taskElement.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Could not create task class 'SuccessfulTask'", exception.getMessage());
        assertInstanceOf(ClassNotFoundException.class, exception.getCause());
    }

    @Test
    void execute_shouldWrapTaskRuntimeFailure() {
        // Arrange
        var taskElement = TaskElement.builder()
                .id("task-1")
                .className(FailingTask.class.getName())
                .build();
        var context = new ProcessContext();

        // Act
        var exception = assertThrows(
                TaskExecutionException.class,
                () -> taskElement.execute(context, null));

        // Assert
        assertEquals(
                "Task '" + FailingTask.class.getName() + "' failed while executing element 'task-1'",
                exception.getMessage());
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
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
