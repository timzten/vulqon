package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class AddEvenFibonacciTermTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Integer current = context.getVariable(ProcessVariables.CURRENT, Integer.class);
        Integer sum = context.getVariable(ProcessVariables.SUM, Integer.class);
        context.setVariable(ProcessVariables.SUM, sum + current);
    }
}
