
package rumu.booktalk.bookformat.dto;

import rumu.booktalk.bookformat.FormatType;

import java.math.BigDecimal;

/**
 * Response representation of a book format.
 */
public record BookFormatResponse(
        Long formatId,
        FormatType formatType,
        BigDecimal price,
        Integer stock
) {
}
