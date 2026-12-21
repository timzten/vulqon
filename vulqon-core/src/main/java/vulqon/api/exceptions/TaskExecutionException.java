package vulqon.api.exceptions;

import vulqon.api.interfaces.VulqonException;

/**
 * Indicates that a task could not be resolved or executed.
 */
public class TaskExecutionException extends IllegalStateException implements VulqonException {
    public TaskExecutionException(String message) {
        super(message);
    }

    public TaskExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
