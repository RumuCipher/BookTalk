package rumu.booktalk.exception;

/**
 * Indicates that a book already exists in wishlist
 */
public class BookAlreadyInWishlistException extends RuntimeException {
    public BookAlreadyInWishlistException(String message) {
        super(message);
    }
}
