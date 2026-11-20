
package rumu.booktalk.book.dto;

import rumu.booktalk.bookformat.dto.BookFormatResponse;
import rumu.booktalk.category.dto.CategoryResponse;

import java.util.List;

/**
 * Response representation of a book, including its category and formats.
 */
public record BookResponse(
        Long bookId,
        String bookTitle,
        String bookAuthor,
        String bookDescription,
        CategoryResponse category,
        List<BookFormatResponse> formats
) {
}
