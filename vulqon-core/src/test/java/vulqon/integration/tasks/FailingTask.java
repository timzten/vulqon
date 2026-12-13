package vulqon.integration.tasks;

import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class FailingTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        throw new RuntimeException("Failing task executed");
    }
}
