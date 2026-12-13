package vulqon.internal.core;

import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.api.exceptions.ProcessDefinitionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonContextDataTest {
    @Test
    void apply_shouldAddJsonObjectVariablesToContext() {
        // Arrange
        var context = new ProcessContext();

        // Act
        JsonContextData.apply("{\"name\":\"Ada\",\"count\":2}", context, "task", "task-1");

        // Assert
        assertEquals("Ada", context.getVariable("name"));
        assertEquals(2, context.getVariable("count"));
    }

    @Test
    void apply_shouldRejectInvalidJsonObject() {
        // Arrange
        var context = new ProcessContext();

        // Act
        var exception = assertThrows(
                ProcessDefinitionException.class,
                () -> JsonContextData.apply("[1,2]", context, "task", "task-1"));

        // Assert
        assertEquals(
                "Data for task element 'task-1' must be a JSON object",
                exception.getMessage());
        assertTrue(context.getVariables().isEmpty());
    }

    @Test
    void apply_shouldRejectMalformedJsonWithCause() {
        // Arrange
        var context = new ProcessContext();

        // Act
        var exception = assertThrows(
                ProcessDefinitionException.class,
                () -> JsonContextData.apply("{invalid", context, "process", "call-1"));

        // Assert
        assertEquals(
                "Data for process element 'call-1' must be a JSON object",
                exception.getMessage());
        assertInstanceOf(Exception.class, exception.getCause());
    }
}
