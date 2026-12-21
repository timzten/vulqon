package vulqon.api.exceptions;

/**
 * Indicates that a task could not be resolved from its configured identifier.
 */
public class TaskResolutionException extends TaskExecutionException {
    public TaskResolutionException(String message) {
        super(message);
    }

    public TaskResolutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
