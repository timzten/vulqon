package vulqon.api.exceptions;

import vulqon.api.interfaces.VulqonException;

/**
 * Indicates invalid or ambiguous process configuration.
 */
public class ProcessDefinitionException extends IllegalArgumentException implements VulqonException {
    public ProcessDefinitionException(String message) {
        super(message);
    }

    public ProcessDefinitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
