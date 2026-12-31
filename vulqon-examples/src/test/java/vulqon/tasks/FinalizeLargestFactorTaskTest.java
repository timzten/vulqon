package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinalizeLargestFactorTaskTest {
    @Test
    void replacesLargestFactorWithRemainingPrime() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.DIVIDEND, 6857L);
        context.setVariable(ProcessVariables.LARGEST_PRIME_FACTOR, 100L);

        new FinalizeLargestFactorTask().execute(context);

        assertEquals(6857L, context.getVariable(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class));
    }

    @Test
    void keepsLargestFactorWhenRemainderIsNotPrime() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.DIVIDEND, 1L);
        context.setVariable(ProcessVariables.LARGEST_PRIME_FACTOR, 6857L);

        new FinalizeLargestFactorTask().execute(context);

        assertEquals(6857L, context.getVariable(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class));
    }
}
