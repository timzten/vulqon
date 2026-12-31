package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class AddCandidateToSumTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Integer candidate = context.getVariable(ProcessVariables.CANDIDATE, Integer.class);
        Integer sum = context.getVariable(ProcessVariables.SUM, Integer.class);
        context.setVariable(ProcessVariables.SUM, sum + candidate);
    }
}
