package rumu.booktalk.wishlist.dto;

import rumu.booktalk.book.dto.BookResponse;

/**
 * Response for adding book in wishlist
 */
public record WishListItemResponse(
        Long userId,
        BookResponse book,
        long currentCount,
        int maximumCount
) {
}
