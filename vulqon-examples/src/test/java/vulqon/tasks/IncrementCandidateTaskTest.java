package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncrementCandidateTaskTest {
    @Test
    void incrementsCandidate() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.CANDIDATE, 4);

        new IncrementCandidateTask().execute(context);

        assertEquals(5, context.getVariable(ProcessVariables.CANDIDATE, Integer.class));
    }
}
