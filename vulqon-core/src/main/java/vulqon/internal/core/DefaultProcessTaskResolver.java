package vulqon.internal.core;

import vulqon.api.exceptions.TaskExecutionException;
import vulqon.api.interfaces.ProcessTask;
import vulqon.spi.ProcessTaskResolver;

/**
 * Creates a new task instance using its fully qualified class name.
 */
public final class DefaultProcessTaskResolver implements ProcessTaskResolver {
    @Override
    public ProcessTask resolve(String identifier) {
        Class<? extends ProcessTask> taskClass;
        try {
            taskClass = Class.forName(identifier).asSubclass(ProcessTask.class);
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new TaskExecutionException("Could not create task class '" + identifier + "'", e);
        }

        try {
            return taskClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new TaskExecutionException(
                    "Could not create task '" + identifier + "'", e);
        }
    }
}
