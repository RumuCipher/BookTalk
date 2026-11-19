package rumu.booktalk.category.dto;

/**
 * Public representation of a category.
 * Exposes category information without returning the JPA entity.
 */
public record CategoryResponse(
        Long categoryId,
        String categoryName
) {
}
