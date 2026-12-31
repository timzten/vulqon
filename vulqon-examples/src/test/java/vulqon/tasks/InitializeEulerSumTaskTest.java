package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InitializeEulerSumTaskTest {
    @Test
    void initializesEulerSumVariables() {
        var context = new ProcessContext();

        new InitializeEulerSumTask().execute(context);

        assertEquals(1, context.getVariable(ProcessVariables.CANDIDATE, Integer.class));
        assertEquals(1000, context.getVariable(ProcessVariables.LIMIT, Integer.class));
        assertEquals(0, context.getVariable(ProcessVariables.SUM, Integer.class));
    }
}
