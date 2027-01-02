package rumu.booktalk.wishlist.dto;

import rumu.booktalk.book.dto.BookResponse;

import java.util.List;

/**
 * Response of all books in the wishlist
 */
public record WishListResponse(
        Long userId,
        List<BookResponse> bookResponses,
        long currentCount,
        int maximumCount
) {
}
