package vulqon;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProjectEuler2ProcessTest {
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
    void sumsEvenFibonacciTermsBelowFourMillion() {
        var context = new ProcessContext();

        registry.startProcessInstanceByName(ProcessNames.PROJECT_EULER_2, context);

        assertEquals(4613732, context.getVariable(ProcessVariables.SUM, Integer.class));
        assertEquals(5702887, context.getVariable(ProcessVariables.CURRENT, Integer.class));
        assertEquals(4000000, context.getVariable(ProcessVariables.LIMIT, Integer.class));
    }
}
