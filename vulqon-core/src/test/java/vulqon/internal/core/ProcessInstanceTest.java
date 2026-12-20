package vulqon.internal.core;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.ProcessExecutionException;
import vulqon.api.exceptions.TaskExecutionException;
import vulqon.spi.ProcessTaskResolver;
import vulqon.internal.core.elements.StartElement;
import vulqon.internal.core.elements.TaskElement;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProcessInstanceTest {
    @Test
    void start_shouldResolveTaskUsingProvidedResolver() {
        // Arrange
        var start = mock(StartElement.class);
        var task = TaskElement.builder()
                .id("task-1")
                .className("injectedTask")
                .build();
        when(start.getId()).thenReturn("start-1");
        when(start.getNext(any(ProcessDefinition.class), any(ProcessContext.class)))
                .thenReturn(Optional.of(task));
        var process = new ProcessDefinition("process-1", "Test", List.of(start, task));
        var context = new ProcessContext();
        var registry = mock(ProcessRegistry.class);
        ProcessTaskResolver resolver = identifier -> {
            assertEquals("injectedTask", identifier);
            return taskContext -> taskContext.setVariable("resolved", true);
        };
        var instance = new ProcessInstance(process, context, registry, resolver);

        // Act
        instance.start();

        // Assert
        assertEquals(true, context.getVariable("resolved"));
    }

    @Test
    void start_shouldExecuteElementsAlongProcessPath() {
        // Arrange
        var start = mock(StartElement.class);
        var task = mock(TaskElement.class);
        var registry = mock(ProcessRegistry.class);
        when(start.getId()).thenReturn("start-1");
        when(start.getNext(any(ProcessDefinition.class), any(ProcessContext.class))).thenReturn(Optional.of(task));
        when(task.getId()).thenReturn("task-1");
        when(task.getNext(any(ProcessDefinition.class), any(ProcessContext.class))).thenReturn(Optional.empty());
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(start, task));
        var instance = new ProcessInstance(process, new ProcessContext(), registry);

        // Act
        instance.start();

        // Assert
        InOrder inOrder = inOrder(start, task);
        inOrder.verify(start).executeWithTaskResolver(
                any(ProcessContext.class), eq(registry), any(ProcessTaskResolver.class));
        inOrder.verify(task).executeWithTaskResolver(
                any(ProcessContext.class), eq(registry), any(ProcessTaskResolver.class));
    }

    @Test
    void start_shouldDoNothing_whenProcessHasNoStartElement() {
        // Arrange
        var task = mock(TaskElement.class);
        var registry = mock(ProcessRegistry.class);
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(task));
        var instance = new ProcessInstance(process, new ProcessContext(), registry);

        // Act
        instance.start();

        // Assert
        verifyNoInteractions(task);
    }

    @Test
    void start_shouldExecuteOnlyStartElement_whenStartHasNoNextElement() {
        // Arrange
        var start = mock(StartElement.class);
        var registry = mock(ProcessRegistry.class);
        when(start.getId()).thenReturn("start-1");
        when(start.getNext(any(ProcessDefinition.class), any(ProcessContext.class))).thenReturn(Optional.empty());
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(start));
        var instance = new ProcessInstance(process, new ProcessContext(), registry);

        // Act
        instance.start();

        // Assert
        verify(start).executeWithTaskResolver(
                any(ProcessContext.class), eq(registry), any(ProcessTaskResolver.class));
    }

    @Test
    void start_shouldWrapVulqonFailureWithProcessAndElementContext() {
        // Arrange
        var start = mock(StartElement.class);
        var context = new ProcessContext();
        var registry = mock(ProcessRegistry.class);
        when(start.getId()).thenReturn("task-1");
        when(start.getType()).thenReturn("task");
        doThrow(new TaskExecutionException("Task failed"))
                .when(start).executeWithTaskResolver(
                        eq(context), eq(registry), any(ProcessTaskResolver.class));
        var process = new ProcessDefinition(
                "process-1", "Test", List.of(start));
        var instance = new ProcessInstance(process, context, registry);

        // Act
        var exception = assertThrows(ProcessExecutionException.class, instance::start);

        // Assert
        assertEquals(
                "Process 'process-1' failed at element 'task-1' (task)",
                exception.getMessage());
        assertInstanceOf(TaskExecutionException.class, exception.getCause());
    }

    @Test
    void start_shouldWrapUnexpectedRuntimeFailure() {
        // Arrange
        var start = mock(StartElement.class);
        var context = new ProcessContext();
        var registry = mock(ProcessRegistry.class);
        when(start.getId()).thenReturn("task-1");
        when(start.getType()).thenReturn("task");
        doThrow(new IllegalStateException("Unexpected failure"))
                .when(start).executeWithTaskResolver(
                        eq(context), eq(registry), any(ProcessTaskResolver.class));
        var process = new ProcessDefinition(
                "process-1", "Test", List.of(start));
        var instance = new ProcessInstance(process, context, registry);

        // Act
        var exception = assertThrows(ProcessExecutionException.class, instance::start);

        // Assert
        assertInstanceOf(IllegalStateException.class, exception.getCause());
    }
}
