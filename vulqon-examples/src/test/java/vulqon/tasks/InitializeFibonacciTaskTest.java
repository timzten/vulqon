package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InitializeFibonacciTaskTest {
    @Test
    void initializesFibonacciVariables() {
        var context = new ProcessContext();

        new InitializeFibonacciTask().execute(context);

        assertEquals(1, context.getVariable(ProcessVariables.PREVIOUS, Integer.class));
        assertEquals(1, context.getVariable(ProcessVariables.CURRENT, Integer.class));
        assertEquals(4000000, context.getVariable(ProcessVariables.LIMIT, Integer.class));
        assertEquals(0, context.getVariable(ProcessVariables.SUM, Integer.class));
    }
}
