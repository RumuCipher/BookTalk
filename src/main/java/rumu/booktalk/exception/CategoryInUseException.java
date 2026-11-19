package rumu.booktalk.exception;

/**
 * Indicates that a category cannot be deleted because books reference it.
 */
public class CategoryInUseException extends RuntimeException {
    public CategoryInUseException(String message) {
        super(message);
    }
}
