
package rumu.booktalk.book;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rumu.booktalk.book.dto.BookResponse;
import rumu.booktalk.book.dto.CreateBookRequest;
import rumu.booktalk.book.dto.UpdateBookFormatPriceRequest;
import rumu.booktalk.book.dto.UpdateBookRequest;
import rumu.booktalk.bookformat.BookFormat;
import rumu.booktalk.bookformat.BookFormatRepository;
import rumu.booktalk.bookformat.FormatType;
import rumu.booktalk.bookformat.dto.BookFormatRequest;
import rumu.booktalk.bookformat.dto.BookFormatResponse;
import rumu.booktalk.bookformat.dto.RestockBookFormatRequest;
import rumu.booktalk.category.Category;
import rumu.booktalk.category.CategoryRepository;
import rumu.booktalk.category.dto.CategoryResponse;
import rumu.booktalk.exception.ConstraintViolations;
import rumu.booktalk.exception.DuplicateBookFormatException;
import rumu.booktalk.exception.InvalidBookFormatException;
import rumu.booktalk.exception.NotFoundException;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Handles book-related business operations.
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private static final String FORMAT_UNIQUE_CONSTRAINT =
            "uk_book_formats_book_format_type";

    private final BookRepository bookRepository;
    private final BookFormatRepository bookFormatRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Creates a book together with all its formats in one transaction.
     * If any format fails validation or persistence, the transaction
     * rolls back so an incomplete book is not committed.
     */
    @Transactional
    public BookResponse createBook(CreateBookRequest request) {

        // A book must reference an existing category.
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException(
                        "Category not found with ID: " + request.categoryId()
                ));

        // Validate rules that depend on the format type and the whole list.
        validateFormats(request.formats());

        // Create the book entity.
        Book book = new Book();
        book.setBookTitle(request.bookTitle().trim());
        book.setBookAuthor(request.bookAuthor().trim());
        book.setBookDescription(
                request.bookDescription() == null
                        ? null
                        : request.bookDescription().trim()
        );
        book.setCategory(category);

        // Flush so the book is persisted before its formats are saved.
        Book savedBook = bookRepository.saveAndFlush(book);

        // Construct the format entities and associate them with the saved book.
        List<BookFormat> formats = request.formats()
                .stream()
                .map(formatRequest -> toEntity(formatRequest, savedBook))
                .toList();

        try {
            // Save all formats and force database constraint checks now.
            List<BookFormat> savedFormats =
                    bookFormatRepository.saveAllAndFlush(formats);

            return toResponse(savedBook, savedFormats);

        } catch (DataIntegrityViolationException exception) {

            if (ConstraintViolations.isViolationOf(exception,  FORMAT_UNIQUE_CONSTRAINT)) {
                throw new DuplicateBookFormatException(
                        "A book cannot have more than one format of the same type"
                );
            }

            // Do not misreport unrelated database failures as duplicate formats.
            throw exception;
        }
    }

    /**
     * Retrieves a book with its category and available formats.
     *
     * @param bookId ID of the requested book
     * @return book details including category and formats
     * @throws NotFoundException if the book does not exist
     */
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long bookId) {

        Book book = bookRepository.findById(bookId).orElseThrow(
                () -> new NotFoundException(
                        "Book not found with Id: " + bookId
                )
        );

        List<BookFormat> formats =
                bookFormatRepository.findByBook_BookIdIn(List.of(book.getBookId()));

        return toResponse(book, formats);
    }

    /**
     * Retrieves a paginated list of books matching the supplied filters.
     *
     * Categories are fetched using an entity graph, while formats are
     * retrieved in a separate batch query to prevent N+1 queries.
     *
     * @param title partial book title
     * @param author partial author name
     * @param categoryId exact category ID
     * @param formatType required format
     * @param pageable pagination and sorting information
     * @return filtered page of book responses
     */
    @Transactional(readOnly = true)
    public Page<BookResponse> getAllBooks(
            String title,
            String author,
            Long categoryId,
            FormatType formatType,
            Pageable pageable
    ) {

        Specification<Book> specification =
                BookSpecifications.withFilters(
                        title, author, categoryId, formatType
                );
        Page<Book> bookPage =
                bookRepository.findAll(specification, pageable);

        List<Long> bookIds = bookPage.getContent()
                .stream()
                .map(Book::getBookId)
                .toList();

        List<BookFormat> formats = bookIds.isEmpty()
                ? List.of()
                : bookFormatRepository.findByBook_BookIdIn(bookIds);

        Map<Long, List<BookFormat>> formatsByBookId = formats.stream()
                .collect(Collectors.groupingBy(
                        format -> format.getBook().getBookId()
                ));

        return bookPage.map(book ->
                toResponse(
                        book,
                        formatsByBookId.getOrDefault(book.getBookId(), List.of())
                ));
    }

    /**
     * Updates a book's descriptive information and category.
     * Existing formats and their inventory remain unchanged.
     *
     * @param bookId ID of the book to update
     * @param request updated book information
     * @return updated book including its existing formats
     * @throws NotFoundException if the book or category does not exist
     */
    @Transactional
    public BookResponse updateBook(Long bookId, UpdateBookRequest request) {

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException(
                        "Book not found with Id: " + bookId
                ));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException(
                        "Category not found with ID: " + request.categoryId()
                ));

        book.setBookTitle(request.bookTitle().trim());
        book.setBookAuthor(request.bookAuthor().trim());
        book.setBookDescription(
                request.bookDescription() == null ?
                        null : request.bookDescription().trim()
        );
        book.setCategory(category);

        List<BookFormat> formats =
                bookFormatRepository.findByBook_BookIdIn(
                        List.of(bookId)
                );

        return toResponse(book, formats);
    }

    /**
     * Updates the price of a format belonging to the specified book.
     *
     * @param bookId owning book ID
     * @param formatId format ID
     * @param request new price
     * @return updated format details
     * @throws NotFoundException if the format does not belong to the book
     */
    @Transactional
    public BookFormatResponse updateFormatPrice(
            Long bookId,
            Long formatId,
            UpdateBookFormatPriceRequest request) {

        BookFormat format =
                bookFormatRepository.findByFormatIdAndBook_BookId(
                        formatId,
                        bookId
                ).orElseThrow(() -> new NotFoundException(
                        "Book format not found for the specified book"
                ));

        format.setPrice(request.price());

        return toBookFormatResponse(format);
    }


    /**
     * Adds inventory to an existing hardcopy format.
     *
     * Uses an atomic database update so concurrent restock operations
     * do not overwrite one another.
     *
     * @param bookId owning book ID
     * @param formatId format ID
     * @param request quantity to add
     * @return format details with the updated stock
     * @throws NotFoundException if the format does not belong to the book
     * @throws InvalidBookFormatException if the format is softcopy
     *                                  or the resulting stock would overflow
     */
    @Transactional
    public BookFormatResponse restockFormat(
            Long bookId,
            Long formatId,
            RestockBookFormatRequest request) {

        BookFormat format =
                bookFormatRepository.findByFormatIdAndBook_BookId(
                        formatId,
                        bookId
                ).orElseThrow(() -> new NotFoundException(
                        "Book format not found for the specified book"
                ));

        if (format.getStock() == null) {
            throw new InvalidBookFormatException(
                    "Only hardcopy formats can be restocked"
            );
        }

        int maximumAllowedStock =
                Integer.MAX_VALUE - request.quantity();

        int updatedRows = bookFormatRepository.addStock(
                bookId,
                formatId,
                request.quantity(),
                maximumAllowedStock
        );

        if (updatedRows != 1) {
            throw new InvalidBookFormatException(
                    "Restock quantity exceeds the maximum supported stock"
            );
        }

        // The repository update clears the persistence context.
        // Fetch the updated database value before constructing the response.
        BookFormat updatedFormat =
                bookFormatRepository.findByFormatIdAndBook_BookId(
                        formatId,
                        bookId
                ).orElseThrow(() -> new NotFoundException(
                        "Book format not found for the specified book"
                ));

        return toBookFormatResponse(updatedFormat);
    }

    /**
     * Validates format combinations and type-specific stock rules.
     */
    private void validateFormats(List<BookFormatRequest> formats) {

        Set<FormatType> seenTypes = EnumSet.noneOf(FormatType.class);

        for (BookFormatRequest format : formats) {

            // A book can have at most one instance of each format type.
            if (!seenTypes.add(format.formatType())) {
                throw new DuplicateBookFormatException(
                        "A book cannot have more than one format of the same type"
                );
            }

            Integer stock = format.stock();

            if (stock != null && stock < 0) {
                throw new InvalidBookFormatException(
                        "Stock cannot be negative"
                );
            }

            if (format.formatType() == FormatType.HARDCOPY && stock == null) {
                throw new InvalidBookFormatException(
                        "Hardcopy format requires a stock quantity"
                );
            }

            if (format.formatType() == FormatType.SOFTCOPY && stock != null) {
                throw new InvalidBookFormatException(
                        "Softcopy format must not have a stock quantity"
                );
            }
        }
    }

    /**
     * Converts a format request into a BookFormat entity.
     */
    private BookFormat toEntity(
            BookFormatRequest request,
            Book book) {

        BookFormat format = new BookFormat();
        format.setFormatType(request.formatType());
        format.setPrice(request.price());
        format.setStock(request.stock());
        format.setBook(book);

        return format;
    }

    /**
     * Converts the saved book and formats into the API response.
     */
    private BookResponse toResponse(
            Book book,
            List<BookFormat> formats) {

        Category category = book.getCategory();

        CategoryResponse categoryResponse = new CategoryResponse(
                category.getCategoryId(),
                category.getCategoryName()
        );

        List<BookFormatResponse> formatResponses = formats.stream()
                .map(format -> new BookFormatResponse(
                        format.getFormatId(),
                        format.getFormatType(),
                        format.getPrice(),
                        format.getStock()
                ))
                .toList();

        return new BookResponse(
                book.getBookId(),
                book.getBookTitle(),
                book.getBookAuthor(),
                book.getBookDescription(),
                categoryResponse,
                formatResponses
        );
    }

    /**
     * Converts a BookFormat entity into its API response representation.
     *
     * @param format format entity
     * @return format response
     */
    private BookFormatResponse toBookFormatResponse(BookFormat format) {

        return new BookFormatResponse(
                format.getFormatId(),
                format.getFormatType(),
                format.getPrice(),
                format.getStock()
        );
    }
}
