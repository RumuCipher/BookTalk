package rumu.booktalk.bookformat.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import rumu.booktalk.bookformat.FormatType;

import java.math.BigDecimal;

/**
 * Request data for one book format during book creation.
 */
public record BookFormatRequest(

        @NotNull(message = "Format type is required")
        FormatType formatType,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.00", inclusive = false,
                message = "Price must be greater than zero")
        @Digits(integer = 8, fraction = 2,
                message = "Price must have at most 8 integer digits and 2 decimal places")
        BigDecimal price,

        @PositiveOrZero(message = "Stock cannot be negative")
        Integer stock

) {
}
