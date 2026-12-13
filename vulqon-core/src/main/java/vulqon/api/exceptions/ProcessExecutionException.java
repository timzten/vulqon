package vulqon.api.exceptions;

import vulqon.api.interfaces.VulqonException;

/**
 * Indicates that a process failed while it was being executed.
 */
public class ProcessExecutionException extends IllegalStateException implements VulqonException {
    public ProcessExecutionException(String message) {
        super(message);
    }

    public ProcessExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
