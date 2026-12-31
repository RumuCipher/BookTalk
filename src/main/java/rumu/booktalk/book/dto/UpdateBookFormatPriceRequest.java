package rumu.booktalk.book.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request payload for changing the price of an existing book format.
 */
public record UpdateBookFormatPriceRequest(

        @NotNull(message = "Price is required")
        @DecimalMin(
                value = "0.00",
                inclusive = false,
                message = "Price must be greater than zero"
        )
        @Digits(
                integer = 8,
                fraction = 2,
                message = "Price must have at most 8 integer digits and 2 decimal places"
        )
        BigDecimal price
) {
}
