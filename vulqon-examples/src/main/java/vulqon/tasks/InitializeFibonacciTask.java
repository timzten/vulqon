package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class InitializeFibonacciTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        context.setVariable(ProcessVariables.PREVIOUS, 1);
        context.setVariable(ProcessVariables.CURRENT, 1);
        context.setVariable(ProcessVariables.LIMIT, 4000000);
        context.setVariable(ProcessVariables.SUM, 0);
    }
}
