package rumu.booktalk.exception;

/**
 * Indicates that a book contains more than one format of the same type.
 */
public class DuplicateBookFormatException extends RuntimeException {
    public DuplicateBookFormatException(String message) {
        super(message);
    }
}
