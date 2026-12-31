package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RemoveFactorTaskTest {
    @Test
    void dividesOutFactorAndRecordsIt() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.DIVIDEND, 21L);
        context.setVariable(ProcessVariables.DIVISOR, 3L);
        context.setVariable(ProcessVariables.LARGEST_PRIME_FACTOR, 1L);

        new RemoveFactorTask().execute(context);

        assertEquals(7L, context.getVariable(ProcessVariables.DIVIDEND, Long.class));
        assertEquals(3L, context.getVariable(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class));
    }
}
