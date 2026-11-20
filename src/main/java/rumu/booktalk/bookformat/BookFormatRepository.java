package rumu.booktalk.bookformat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides database operations for book formats, including
 * their prices, format types, and inventory information.
 */
public interface BookFormatRepository
        extends JpaRepository<BookFormat, Long> {

    /**
     * Retrieves all formats belonging to a collection of books.
     * Used to avoid executing one format query per book.
     */
    List<BookFormat> findByBook_BookIdIn(Collection<Long> bookIds);
}
