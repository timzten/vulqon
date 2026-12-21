package vulqon.internal.core;

import vulqon.api.exceptions.TaskResolutionException;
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
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            if (classLoader == null) {
                classLoader = DefaultProcessTaskResolver.class.getClassLoader();
            }
            taskClass = Class.forName(identifier, false, classLoader).asSubclass(ProcessTask.class);
        } catch (ReflectiveOperationException | ClassCastException | LinkageError e) {
            throw new TaskResolutionException("Could not create task class '" + identifier + "'", e);
        }

        try {
            return taskClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new TaskResolutionException(
                    "Could not create task '" + identifier + "'", e);
        }
    }
}
