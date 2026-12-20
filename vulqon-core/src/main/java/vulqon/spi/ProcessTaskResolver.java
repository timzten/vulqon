package vulqon.spi;

import vulqon.api.interfaces.ProcessTask;

/**
 * Resolves a task configured on a process element.
 *
 * <p>The identifier is the value of the task element's {@code className}
 * attribute. Implementations may interpret it as a class name, bean name, or
 * another application-specific task identifier.</p>
 */
@FunctionalInterface
public interface ProcessTaskResolver {
    /**
     * Resolves a task instance for the given identifier.
     *
     * @param identifier the task identifier configured in the process diagram
     * @return the task instance to execute
     */
    ProcessTask resolve(String identifier);
}

