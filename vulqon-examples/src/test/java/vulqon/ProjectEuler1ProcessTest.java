package vulqon;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProjectEuler1ProcessTest {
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
    void sumsMultiplesOfThreeOrFiveBelowOneThousand() {
        var context = new ProcessContext();

        registry.startProcessInstanceByName(ProcessNames.PROJECT_EULER_1, context);

        assertEquals(233168, context.getVariable(ProcessVariables.SUM, Integer.class));
        assertEquals(1000, context.getVariable(ProcessVariables.CANDIDATE, Integer.class));
    }
}
