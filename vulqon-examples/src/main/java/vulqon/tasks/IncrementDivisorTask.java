package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class IncrementDivisorTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Long divisor = context.getVariable(ProcessVariables.DIVISOR, Long.class);
        context.setVariable(ProcessVariables.DIVISOR, divisor == 2L ? 3L : divisor + 2L);
    }
}
