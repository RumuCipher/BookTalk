package rumu.booktalk.category;

import org.springframework.data.jpa.repository.JpaRepository;

// Provides database operations for Category entities
// Standard CRUD operations are inherited from JpaRepository
public interface CategoryRepository extends JpaRepository<Category,Long> {

    /**
     * Checks whether a category exists with the given name,
     * ignoring differences in letter case.
     */
    boolean existsByCategoryNameIgnoreCase(String categoryName);

    /**
     * Checks for a duplicate name while excluding the category
     * currently being updated.
     */
    boolean existsByCategoryNameIgnoreCaseAndCategoryIdNot(
            String categoryName,
            Long categoryId
    );
}
