package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdvanceFibonacciTaskTest {
    @Test
    void advancesToNextFibonacciTerms() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.PREVIOUS, 1);
        context.setVariable(ProcessVariables.CURRENT, 2);

        new AdvanceFibonacciTask().execute(context);

        assertEquals(2, context.getVariable(ProcessVariables.PREVIOUS, Integer.class));
        assertEquals(3, context.getVariable(ProcessVariables.CURRENT, Integer.class));
    }
}
