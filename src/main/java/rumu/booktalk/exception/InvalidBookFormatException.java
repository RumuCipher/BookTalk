package rumu.booktalk.exception;

/**
 * Indicates that a book format violates its business rules.
 */
public class InvalidBookFormatException extends RuntimeException {
    public InvalidBookFormatException(String message) {
        super(message);
    }
}
