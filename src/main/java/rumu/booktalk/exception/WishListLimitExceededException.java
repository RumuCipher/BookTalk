package rumu.booktalk.exception;

/**
 * indicates maximum threshold of 50 books adding in wishlist is exceeded
 */
public class WishListLimitExceededException extends RuntimeException {
    public WishListLimitExceededException(String message) {
        super(message);
    }
}
