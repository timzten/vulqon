package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class FinalizeLargestFactorTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Long dividend = context.getVariable(ProcessVariables.DIVIDEND, Long.class);
        Long largestPrimeFactor = context.getVariable(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class);

        if (dividend > 1L && dividend > largestPrimeFactor) {
            context.setVariable(ProcessVariables.LARGEST_PRIME_FACTOR, dividend);
        }
    }
}
