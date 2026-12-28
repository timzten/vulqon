package vulqon.api;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProcessContextTest {
    @Test
    void getVariable_shouldReturnNull_whenContextIsEmpty() {
        // Arrange
        var context = new ProcessContext();

        // Act
        var value = context.getVariable("missing");

        // Assert
        assertNull(value);
    }

    @Test
    void setVariable_shouldStoreValue_whenVariableIsNew() {
        // Arrange
        var context = new ProcessContext();

        // Act
        context.setVariable("status", "approved");
        var value = context.getVariable("status");

        // Assert
        assertEquals("approved", value);
    }

    @Test
    void setVariable_shouldReplaceValue_whenVariableAlreadyExists() {
        // Arrange
        var context = new ProcessContext();
        context.setVariable("status", "pending");

        // Act
        context.setVariable("status", "approved");
        var value = context.getVariable("status");

        // Assert
        assertEquals("approved", value);
    }

    @Test
    void constructor_shouldUseProvidedVariableMap() {
        // Arrange
        Map<String, Object> variables = new HashMap<>();
        var result = new Object();

        // Act
        var context = new ProcessContext(variables);
        context.setVariable("result", result);

        // Assert
        assertSame(result, variables.get("result"));
        assertSame(result, context.getVariable("result"));
    }

    @Test
    void constructor_shouldReadExistingVariablesFromProvidedMap() {
        // Arrange
        var variables = new HashMap<String, Object>();
        variables.put("customerId", 123);

        // Act
        var context = new ProcessContext(variables);
        var value = context.getVariable("customerId");

        // Assert
        assertEquals(123, value);
    }

    @Test
    void getVariable_shouldReturnValueAsRequestedType() {
        // Arrange
        var context = new ProcessContext();
        context.setVariable("customerId", 123);

        // Act
        Integer value = context.getVariable("customerId", Integer.class);

        // Assert
        assertEquals(123, value);
    }

    @Test
    void getVariable_shouldReturnNullAsRequestedType_whenVariableIsMissing() {
        // Arrange
        var context = new ProcessContext();

        // Act
        Integer value = context.getVariable("missing", Integer.class);

        // Assert
        assertNull(value);
    }

    @Test
    void getVariable_shouldThrow_whenValueIsNotRequestedType() {
        // Arrange
        var context = new ProcessContext();
        context.setVariable("customerId", "123");

        // Act & Assert
        assertThrows(ClassCastException.class,
                () -> context.getVariable("customerId", Integer.class));
    }
}
