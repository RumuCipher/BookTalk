
package rumu.booktalk.book;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rumu.booktalk.book.dto.BookResponse;
import rumu.booktalk.book.dto.CreateBookRequest;
import rumu.booktalk.bookformat.BookFormat;
import rumu.booktalk.bookformat.BookFormatRepository;
import rumu.booktalk.bookformat.FormatType;
import rumu.booktalk.bookformat.dto.BookFormatRequest;
import rumu.booktalk.bookformat.dto.BookFormatResponse;
import rumu.booktalk.category.Category;
import rumu.booktalk.category.CategoryRepository;
import rumu.booktalk.category.dto.CategoryResponse;
import rumu.booktalk.exception.ConstraintViolations;
import rumu.booktalk.exception.DuplicateBookFormatException;
import rumu.booktalk.exception.InvalidBookFormatException;
import rumu.booktalk.exception.NotFoundException;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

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
}
