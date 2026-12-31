package vulqon.tasks;

import org.junit.jupiter.api.Test;
import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddEvenFibonacciTermTaskTest {
    @Test
    void addsCurrentTermToSum() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.CURRENT, 34);
        context.setVariable(ProcessVariables.SUM, 44);

        new AddEvenFibonacciTermTask().execute(context);

        assertEquals(78, context.getVariable(ProcessVariables.SUM, Integer.class));
    }
}
