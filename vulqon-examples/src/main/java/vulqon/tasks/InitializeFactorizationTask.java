package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class InitializeFactorizationTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        context.setVariable(ProcessVariables.DIVIDEND, 600851475143L);
        context.setVariable(ProcessVariables.DIVISOR, 2L);
        context.setVariable(ProcessVariables.LARGEST_PRIME_FACTOR, 1L);
    }
}
