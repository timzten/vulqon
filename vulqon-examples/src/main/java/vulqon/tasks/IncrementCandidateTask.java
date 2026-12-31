package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class IncrementCandidateTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Integer candidate = context.getVariable(ProcessVariables.CANDIDATE, Integer.class);
        context.setVariable(ProcessVariables.CANDIDATE, candidate + 1);
    }
}
