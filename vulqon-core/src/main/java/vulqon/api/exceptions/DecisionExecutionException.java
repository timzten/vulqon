package vulqon.api.exceptions;

import vulqon.api.interfaces.VulqonException;

/**
 * Indicates that a decision condition could not be evaluated.
 */
public class DecisionExecutionException extends IllegalArgumentException implements VulqonException {
    public DecisionExecutionException(String message) {
        super(message);
    }

    public DecisionExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
