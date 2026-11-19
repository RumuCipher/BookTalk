package rumu.booktalk.exception;

/**
 * Indicates that a requested resource does not exist.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
