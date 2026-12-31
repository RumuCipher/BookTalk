package rumu.booktalk.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request payload for updating a book's descriptive information
 * and category. Existing book formats remain unchanged.
 */
public record UpdateBookRequest(

        @NotBlank(message = "Book title is required")
        @Size(max = 255, message = "Book title must not exceed 255 characters")
        String bookTitle,

        @NotBlank(message = "Book author is required")
        @Size(max = 255, message = "Book author must not exceed 255 characters")
        String bookAuthor,

        @Size(max = 255, message = "Book description must not exceed 255 characters")
        String bookDescription,

        @NotNull(message = "Category ID is required")
        @Positive(message = "Category ID must be positive")
        Long categoryId
) {
}
