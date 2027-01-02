package rumu.booktalk.wishlist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Provides database operations for wishlist entries.
 * WishListId represents the composite primary key (userId + bookId).
 */
public interface WishListRepository
        extends JpaRepository<WishList, WishListId> {

    /**
     * Checks how many books are there in this user's wishlist
     */
    long countByIdUserId(Long userId);

    /**
     * Checks whether this pair (userid, bookId) already exists
     * @param userId unique identifier for user
     * @param bookId unique identifier for book
     * @return {@code true} if a combination exits; {@code false} otherwise
     */
    boolean existsByIdUserIdAndIdBookId(Long userId, Long bookId);

    /**
     * Gets all books in the wishlist of a user
     * @param userId unique identifier for user
     */
    List<WishList> findAllByIdUserIdOrderByBook_BookTitleAsc(Long userId);

    /**
     * Deletes a book from wishlist
     */
    void deleteByIdUserIdAndIdBookId(Long userId, Long bookId);
}
