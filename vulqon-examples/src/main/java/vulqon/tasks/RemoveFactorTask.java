package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class RemoveFactorTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Long dividend = context.getVariable(ProcessVariables.DIVIDEND, Long.class);
        Long divisor = context.getVariable(ProcessVariables.DIVISOR, Long.class);

        context.setVariable(ProcessVariables.DIVIDEND, dividend / divisor);
        context.setVariable(ProcessVariables.LARGEST_PRIME_FACTOR, divisor);
    }
}
