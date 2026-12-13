package vulqon.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ProcessRegistryTest {
    @Test
    void createDefault_shouldReturnRegistry() {
        // Act
        var registry = ProcessRegistry.createDefault();

        // Assert
        assertNotNull(registry);
    }
}
