package vulqon.integration.tasks;

import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class IncrementCounter implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        var counter = (Integer) context.getVariable("counter");

        context.setVariable("counter", counter + 1);
    }
}
