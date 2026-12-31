package rumu.booktalk.bookformat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    /**
     * Finds a format belonging to a particular book.
     *
     * @param formatId format ID
     * @param bookId owning book ID
     * @return matching format, if present
     */
    Optional<BookFormat> findByFormatIdAndBook_BookId(long formatId, long bookId);

    /**
     * Atomically adds inventory to a hardcopy format.
     *
     * The database performs the increment directly, avoiding a
     * read-modify-save sequence that could lose concurrent updates.
     *
     * @return number of updated rows
     */
    @Modifying(
            flushAutomatically = true,
            clearAutomatically = true
    )
    @Query("""
        UPDATE BookFormat bf
        SET bf.stock = bf.stock + :quantity
        WHERE bf.formatId = :formatId
          AND bf.book.bookId = :bookId
          AND bf.stock IS NOT NULL
          AND bf.stock <= :maximumAllowedStock
        """)
    int addStock(
            @Param("bookId") Long bookId,
            @Param("formatId") Long formatId,
            @Param("quantity") Integer quantity,
            @Param("maximumAllowedStock") Integer maximumAllowedStock
    );
}
