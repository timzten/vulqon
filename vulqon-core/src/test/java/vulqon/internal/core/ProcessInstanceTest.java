package vulqon.internal.core;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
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

class ProcessInstanceTest {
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
        inOrder.verify(start).execute(any(ProcessContext.class), eq(registry));
        inOrder.verify(task).execute(any(ProcessContext.class), eq(registry));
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
        verify(start).execute(any(ProcessContext.class), eq(registry));
    }
}
