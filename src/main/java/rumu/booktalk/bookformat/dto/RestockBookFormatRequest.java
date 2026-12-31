package rumu.booktalk.bookformat.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request payload for adding inventory to an existing hardcopy format.
 */
public record RestockBookFormatRequest(

        @NotNull(message = "Restock quantity is required")
        @Positive(message = "Restock quantity must be greater than zero")
        Integer quantity
) {
}
