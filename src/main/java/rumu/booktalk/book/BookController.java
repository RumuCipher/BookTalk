
package rumu.booktalk.book;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rumu.booktalk.book.dto.BookResponse;
import rumu.booktalk.book.dto.CreateBookRequest;
import rumu.booktalk.book.dto.UpdateBookFormatPriceRequest;
import rumu.booktalk.book.dto.UpdateBookRequest;
import rumu.booktalk.bookformat.FormatType;
import rumu.booktalk.bookformat.dto.BookFormatResponse;
import rumu.booktalk.bookformat.dto.RestockBookFormatRequest;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final BookPageableFactory pageableFactory;

    /**
     * Creates a book with its formats.
     * Only administrators can create books.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody CreateBookRequest request) {

        BookResponse response = bookService.createBook(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves a book by its ID.
     * This endpoint is publicly accessible.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id){

        return ResponseEntity.ok(bookService.getBookById(id));
    }

    /**
     * Retrieves a paginated list of books matching the supplied filters.
     *
     * @param title optional partial book title
     * @param author optional partial author name
     * @param categoryId optional category ID
     * @param formatType optional book format
     * @param page requested zero-based page number
     * @param size number of books per page
     * @param request provides the raw sorting parameters
     * @return a paginated list of matching books
     */
    @GetMapping
    public ResponseEntity<Page<BookResponse>> getAllBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) FormatType formatType,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            HttpServletRequest request
    ){

        String[] sortParameters = request.getParameterValues("sort");

        List<String> sort = sortParameters == null ?
                List.of() : Arrays.asList(sortParameters);

        Pageable pageable = pageableFactory.create(page, size, sort);

        return ResponseEntity.ok(bookService.getAllBooks(
                title, author, categoryId, formatType, pageable
        ));
    }

    /**
     * Updates a book's descriptive information and category.
     * Only administrators can update books.
     */
    @PutMapping("/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable Long bookId,
            @Valid @RequestBody UpdateBookRequest request
    ) {

        return ResponseEntity.ok(
                bookService.updateBook(bookId, request)
        );
    }

    /**
     * Updates the price of a book format.
     * Only administrators can change format prices.
     */
    @PatchMapping("/{bookId}/formats/{formatId}/price")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookFormatResponse> updateFormatPrice(
            @PathVariable Long bookId,
            @PathVariable Long formatId,
            @Valid @RequestBody UpdateBookFormatPriceRequest request
    ) {

        return ResponseEntity.ok(
                bookService.updateFormatPrice(bookId, formatId, request)
        );
    }


    /**
     * Adds stock to an existing hardcopy format.
     * Only administrators can restock inventory.
     */
    @PostMapping("/{bookId}/formats/{formatId}/restock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookFormatResponse> restockFormat(
            @PathVariable Long bookId,
            @PathVariable Long formatId,
            @Valid @RequestBody RestockBookFormatRequest request) {

        return ResponseEntity.ok(
                bookService.restockFormat(bookId, formatId, request)
        );
    }
}
