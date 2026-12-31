package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddCandidateToSumTaskTest {
    @Test
    void addsCandidateToSum() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.CANDIDATE, 15);
        context.setVariable(ProcessVariables.SUM, 10);

        new AddCandidateToSumTask().execute(context);

        assertEquals(25, context.getVariable(ProcessVariables.SUM, Integer.class));
    }
}
