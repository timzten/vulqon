package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncrementDivisorTaskTest {
    @Test
    void advancesFromTwoToThree() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.DIVISOR, 2L);

        new IncrementDivisorTask().execute(context);

        assertEquals(3L, context.getVariable(ProcessVariables.DIVISOR, Long.class));
    }

    @Test
    void advancesOddDivisorByTwo() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.DIVISOR, 7L);

        new IncrementDivisorTask().execute(context);

        assertEquals(9L, context.getVariable(ProcessVariables.DIVISOR, Long.class));
    }
}
