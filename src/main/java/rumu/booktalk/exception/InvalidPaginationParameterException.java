package rumu.booktalk.exception;

/**
 * Indicates that a pagination or sorting parameter
 * contains an invalid value.
 */
public class InvalidPaginationParameterException extends RuntimeException {
    public InvalidPaginationParameterException(String message) {
        super(message);
    }
}
