package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class AdvanceFibonacciTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Integer previous = context.getVariable(ProcessVariables.PREVIOUS, Integer.class);
        Integer current = context.getVariable(ProcessVariables.CURRENT, Integer.class);
        context.setVariable(ProcessVariables.PREVIOUS, current);
        context.setVariable(ProcessVariables.CURRENT, previous + current);
    }
}
