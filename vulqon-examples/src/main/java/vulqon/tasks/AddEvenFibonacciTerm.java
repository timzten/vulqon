package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class AddEvenFibonacciTerm implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        var current = (Integer) context.getVariable(ProcessVariables.PV_CURRENT);
        var result = (Integer) context.getVariable(ProcessVariables.PV_RESULT);

        context.setVariable(ProcessVariables.PV_RESULT, Math.addExact(result, current));
    }
}
