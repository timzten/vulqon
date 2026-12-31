package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InitializeFactorizationTaskTest {
    @Test
    void initializesFactorizationVariables() {
        var context = new ProcessContext();

        new InitializeFactorizationTask().execute(context);

        assertEquals(600851475143L, context.getVariable(ProcessVariables.DIVIDEND, Long.class));
        assertEquals(2L, context.getVariable(ProcessVariables.DIVISOR, Long.class));
        assertEquals(1L, context.getVariable(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class));
    }
}
