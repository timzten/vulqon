package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class AdvanceFibonacciSequence implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        var previous = (Integer) context.getVariable(ProcessVariables.PV_PREVIOUS);
        var current = (Integer) context.getVariable(ProcessVariables.PV_CURRENT);

        context.setVariable(ProcessVariables.PV_PREVIOUS, current);
        context.setVariable(ProcessVariables.PV_CURRENT, Math.addExact(previous, current));
    }
}
