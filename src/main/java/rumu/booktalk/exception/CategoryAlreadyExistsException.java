package rumu.booktalk.exception;

/**
 * Indicates that a category name is already in use.
 */
public class CategoryAlreadyExistsException extends RuntimeException {
    public CategoryAlreadyExistsException(String message) {
        super(message);
    }
}
