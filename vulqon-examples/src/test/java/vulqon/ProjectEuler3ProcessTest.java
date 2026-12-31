package vulqon;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import vulqon.api.ProcessRegistry;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProjectEuler3ProcessTest {
    private static ProcessRegistry registry;

    @BeforeAll
    static void loadProcesses() {
        registry = new ProcessRegistry();
        registry.loadDirectory(Path.of("src/main/resources"));
    }

    @Test
    void diagramsAreValid() {
        registry.validate();
    }

    @Test
    void findsLargestPrimeFactor() {
        Long result = registry.callProcess(ProcessNames.PROJECT_EULER_3)
                .andReturn(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class);

        assertEquals(6857L, result);
    }
}
