
package rumu.booktalk.book;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rumu.booktalk.book.dto.BookResponse;
import rumu.booktalk.book.dto.CreateBookRequest;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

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
}
