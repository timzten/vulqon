package vulqon.api.exceptions;

import vulqon.api.interfaces.VulqonException;

/**
 * Indicates that a Draw.io file could not be read or initialized.
 */
public class DrawioImportException extends IllegalArgumentException implements VulqonException {
    public DrawioImportException(String message) {
        super(message);
    }

    public DrawioImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
