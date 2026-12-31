package rumu.booktalk.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Provides CRUD operations and flexible, paginated searches for books.
 */
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    /**
     * Checks whether any book references the specified category.
     */
    boolean existsByCategory_CategoryId(Long categoryId);

    /**
     * Retrieves books with their categories in the same query.
     *
     * @param specification filtering conditions
     * @param pageable pagination and sorting information
     * @return a page of books with categories loaded
     */
    @EntityGraph(attributePaths = "category")
    Page<Book> findAll(
            Specification<Book> specification,
            Pageable pageable
    );
}

