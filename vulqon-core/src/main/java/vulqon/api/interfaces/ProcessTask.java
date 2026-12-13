package vulqon.api.interfaces;

import vulqon.api.ProcessContext;

/**
 * Represents a single executable task in a process.
 */
public interface ProcessTask {
    /**
     * Executes this task with the supplied process context.
     *
     * @param context the context containing the process state and execution data
     */
    void execute(ProcessContext context);
}
