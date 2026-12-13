package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class IncrementCounter implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        var counter = (Integer) context.getVariable(ProcessVariables.PV_COUNTER);

        context.setVariable(ProcessVariables.PV_COUNTER, counter + 1);
    }
}
