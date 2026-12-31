package rumu.booktalk.book;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import rumu.booktalk.bookformat.BookFormat;
import rumu.booktalk.bookformat.FormatType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds dynamic database queries for filtering books.
 */
public class BookSpecifications {

    private BookSpecifications() {
        // Utility class; prevent instantiation.
    }

    /**
     * Creates a specification using only the supplied filters.
     *
     * @param title partial book title
     * @param author partial author name
     * @param categoryId exact category ID
     * @param formatType required book format
     * @return combined book filtering specification
     */
    public static Specification<Book> withFilters(
            String title,
            String author,
            Long categoryId,
            FormatType formatType
    ) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if(title != null && !title.isBlank()) {
                String pattern = "%"
                        + escapeLikePattern(title.trim().toLowerCase(Locale.ROOT)) + "%";

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("bookTitle")),
                                pattern,
                                '\\'
                        )
                );
            }

            if(author != null && !author.isBlank()) {

                String pattern = "%" +
                        escapeLikePattern(author.trim().toLowerCase(Locale.ROOT)) + "%";

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("bookAuthor")),
                                pattern,
                                '\\'
                        )
                );
            }

            if(categoryId != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("category").get("categoryId"),
                                categoryId
                        )
                );
            }

            if(formatType != null) {

                Subquery<Integer> subquery = query.subquery(Integer.class);
                Root<BookFormat> formatRoot = subquery.from(BookFormat.class);
                subquery.select(criteriaBuilder.literal(1));
                subquery.where(
                        criteriaBuilder.equal(
                                formatRoot.get("book").get("bookId"),
                                root.get("bookId")
                        ),
                        criteriaBuilder.equal(
                                formatRoot.get("formatType"),
                                formatType
                        )
                );

                predicates.add(
                        criteriaBuilder.exists(subquery)
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }

    /**
     * Escapes SQL LIKE wildcard characters so they are treated literally.
     */
    private static String escapeLikePattern(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
