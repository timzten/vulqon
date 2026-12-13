package vulqon.tasks;

import vulqon.ProcessVariables;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;
import vulqon.api.annotations.Task;

@Task("UpdateResult")
public class UpdateResult implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        var counter = (Integer) context.getVariable(ProcessVariables.PV_COUNTER);
        var result = (Integer) context.getVariable(ProcessVariables.PV_RESULT);

        context.setVariable(ProcessVariables.PV_RESULT, result + counter);
    }
}
