package rumu.booktalk.book;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import rumu.booktalk.exception.InvalidPaginationParameterException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Creates validated Pageable instances for book queries.
 *
 * Centralizes pagination defaults, size limits, and sorting rules
 * so controllers do not need to implement these checks themselves.
 */
@Component
public class BookPageableFactory {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "bookId",
            "bookTitle",
            "bookAuthor"
    );

    private static final Sort DEFAULT_SORT =
            Sort.by(Sort.Direction.ASC, "bookId");

    @Value("${booktalk.pagination.default-page-size:20}")
    private int defaultPageSize;

    @Value("${booktalk.pagination.max-page-size:50}")
    private int maxPageSize;

    /**
     * Creates a Pageable after validating the supplied parameters.
     *
     * @param page requested zero-based page number
     * @param size requested page size
     * @param sortParameters sorting expressions such as "bookTitle,asc"
     * @return a validated Pageable instance
     */
    public Pageable create(
            Integer page,
            Integer size,
            List<String> sortParameters
    ) {

        int resolvedPage = page == null ? 0 : page;
        int resolvedSize = size == null? defaultPageSize: size;

        if (resolvedPage < 0) {
            throw new InvalidPaginationParameterException(
                    "Page number can not be negative"
            );
        }

        if (resolvedSize <= 0) {
            throw new InvalidPaginationParameterException(
                    "Page size must be greater than zero"
            );
        }

        if (resolvedSize > maxPageSize) {
            throw new InvalidPaginationParameterException(
                    "Page size cannot exceed " + maxPageSize
            );
        }

        Sort sort = createSort(sortParameters);

        return PageRequest.of(resolvedPage, resolvedSize, sort);
    }

    /**
     * Validates and constructs sorting rules.
     *
     * @param sortParameters requested sorting expressions
     * @return validated Sort object
     */
    private Sort createSort(List<String> sortParameters) {

        if (sortParameters == null || sortParameters.isEmpty()) {
            return DEFAULT_SORT;
        }

        List<Sort.Order> orders = new ArrayList<>();

        for (String expression : sortParameters) {

            if (expression == null || expression.isBlank()) {
                throw new InvalidPaginationParameterException(
                        "Sort must follow the format: field,direction"
                );
            }

            String[] parts = expression.split(",", -1);

            if (parts.length != 2) {
                throw new InvalidPaginationParameterException(
                        "Sort must follow the format: field, direction"
                );
            }

            String field = parts[0].trim();
            String direction = parts[1].trim();

            if (!ALLOWED_SORT_FIELDS.contains(field)) {
                throw new InvalidPaginationParameterException(
                        "Sorting by " + field + " is not allowed"
                );
            }

            Sort.Direction sortDirection;

            try {
                sortDirection = Sort.Direction.fromString(direction);
            }catch (IllegalArgumentException exception) {
                throw new InvalidPaginationParameterException(
                        "Sort direction must be 'asc' or 'desc'"
                );
            }

            orders.add(new Sort.Order(sortDirection, field));
        }

        return Sort.by(orders);
    }
}
