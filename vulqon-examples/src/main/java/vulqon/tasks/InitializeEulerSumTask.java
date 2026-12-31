package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class InitializeEulerSumTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        context.setVariable(ProcessVariables.CANDIDATE, 1);
        context.setVariable(ProcessVariables.LIMIT, 1000);
        context.setVariable(ProcessVariables.SUM, 0);
    }
}
