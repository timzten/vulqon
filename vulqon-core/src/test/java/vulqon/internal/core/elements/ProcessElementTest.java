package vulqon.internal.core.elements;

import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.ProcessDefinitionException;
import vulqon.api.exceptions.ProcessExecutionException;
import vulqon.internal.core.ProcessDefinition;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ProcessElementTest {
    @Test
    void execute_shouldStartLinkedProcess() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .link("data:page,process-2")
                .build();
        var context = new ProcessContext();
        var registry = mock(ProcessRegistry.class);

        // Act
        element.execute(context, registry);

        // Assert
        verify(registry).startProcessInstanceById("process-2", context);
    }

    @Test
    void execute_shouldAddJsonDataToContextBeforeStartingLinkedProcess() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .link("data:page,process-2")
                .data("{\"accountId\":42,\"options\":{\"active\":true}}")
                .build();
        var context = new ProcessContext();
        var registry = mock(ProcessRegistry.class);
        doAnswer(invocation -> {
            assertEquals(42, context.getVariable("accountId"));
            assertEquals(Map.of("active", true), context.getVariable("options"));
            return null;
        }).when(registry).startProcessInstanceById("process-2", context);

        // Act
        element.execute(context, registry);

        // Assert
        verify(registry).startProcessInstanceById("process-2", context);
    }

    @Test
    void execute_shouldFail_whenLinkIsMissing() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .build();

        // Act
        var exception = assertThrows(
                ProcessDefinitionException.class,
                () -> element.execute(new ProcessContext(), mock(ProcessRegistry.class)));

        // Assert
        assertEquals("Process element 'call-1' has no link configured", exception.getMessage());
    }

    @Test
    void execute_shouldFail_whenLinkDoesNotContainProcessId() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .link("data:page/id")
                .build();

        // Act
        var exception = assertThrows(
                ProcessDefinitionException.class,
                () -> element.execute(new ProcessContext(), mock(ProcessRegistry.class)));

        // Assert
        assertEquals("Process element 'call-1' has an invalid link: data:page/id", exception.getMessage());
    }

    @Test
    void execute_shouldFail_whenLinkHasNoProcessIdAfterSeparator() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .link("data:page,")
                .build();

        // Act
        var exception = assertThrows(
                ProcessDefinitionException.class,
                () -> element.execute(new ProcessContext(), mock(ProcessRegistry.class)));

        // Assert
        assertEquals("Process element 'call-1' has an invalid link: data:page,", exception.getMessage());
    }

    @Test
    void execute_shouldFail_whenRegistryIsMissing() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .link("data:page,process-2")
                .build();

        // Act
        var exception = assertThrows(
                ProcessExecutionException.class,
                () -> element.execute(new ProcessContext(), null));

        // Assert
        assertEquals("Process element 'call-1' requires a process registry", exception.getMessage());
    }

    @Test
    void getNext_shouldReturnConnectedElement_whenConnectionExists() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .build();
        var connection = ConnectionElement.builder()
                .source("call-1")
                .target("task-1")
                .build();
        var nextElement = TaskElement.builder()
                .id("task-1")
                .build();
        var process = new ProcessDefinition(
                "process-1",
                "Test",
                List.of(element, connection, nextElement));

        // Act
        var next = element.getNext(process, new ProcessContext());

        // Assert
        assertTrue(next.isPresent());
        assertSame(nextElement, next.orElseThrow());
    }

    @Test
    void getNext_shouldReturnEmpty_whenConnectionDoesNotExist() {
        // Arrange
        var element = ProcessElement.builder()
                .id("call-1")
                .build();
        var process = new ProcessDefinition("process-1", "Test", List.of(element));

        // Act
        var next = element.getNext(process, new ProcessContext());

        // Assert
        assertTrue(next.isEmpty());
    }
}
