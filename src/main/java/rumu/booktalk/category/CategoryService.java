package rumu.booktalk.category;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rumu.booktalk.book.BookRepository;
import rumu.booktalk.category.dto.CategoryRequest;
import rumu.booktalk.category.dto.CategoryResponse;
import rumu.booktalk.exception.CategoryAlreadyExistsException;
import rumu.booktalk.exception.CategoryInUseException;
import rumu.booktalk.exception.ConstraintViolations;
import rumu.booktalk.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    /** Case-insensitive unique index on category names (created manually in SQL). */
    private static final String NAME_UNIQUE_CONSTRAINT = "uk_categories_name_lower";

    /** Foreign key from books.category_id to categories (named in Book entity). */
    private static final String BOOK_CATEGORY_FK = "fk_books_category";

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    /**
     * Creates a category after checking for a case-insensitive duplicate.
     */
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        String categoryName = normalizeName(request.categoryName());

        if (categoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
            throw new CategoryAlreadyExistsException(
                    "A category with this name already exists"
            );
        }

        Category category = new Category();
        category.setCategoryName(categoryName);

        return saveCategory(category);
    }

    /**
     * Returns all categories sorted alphabetically by name.
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "categoryName"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Updates an existing category after checking for duplicate names.
     */
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {

        Category category = findCategoryById(categoryId);
        String categoryName = normalizeName(request.categoryName());

        if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(
                categoryName, categoryId)) {

            throw new CategoryAlreadyExistsException(
                    "A category with this name already exists"
            );
        }

        category.setCategoryName(categoryName);

        return saveCategory(category);
    }

    /**
     * Deletes a category only when no books reference it.
     */
    @Transactional
    public void deleteCategory(Long categoryId) {

        Category category = findCategoryById(categoryId);

        if (bookRepository.existsByCategory_CategoryId(categoryId)) {
            throw new CategoryInUseException(
                    "Cannot delete this category because books are assigned to it"
            );
        }

        try {
            categoryRepository.delete(category);
            categoryRepository.flush();

        } catch (DataIntegrityViolationException exception) {

            // A book was added after the check above; the foreign key caught it.
            if (ConstraintViolations.isViolationOf(exception, BOOK_CATEGORY_FK)) {
                throw new CategoryInUseException(
                        "Cannot delete this category because books are assigned to it"
                );
            }

            throw exception;
        }
    }

    /**
     * Flushes immediately so database uniqueness violations occur
     * inside this method and can be translated into a domain exception.
     */
    private CategoryResponse saveCategory(Category category) {

        try {
            Category savedCategory = categoryRepository.saveAndFlush(category);
            return toResponse(savedCategory);

        } catch (DataIntegrityViolationException exception) {

            if (ConstraintViolations.isViolationOf(exception, NAME_UNIQUE_CONSTRAINT)) {
                throw new CategoryAlreadyExistsException(
                        "A category with this name already exists"
                );
            }

            // Preserve unrelated database integrity failures.
            throw exception;
        }
    }

    /**
     * Retrieves a category or raises a not-found exception.
     */
    private Category findCategoryById(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException(
                        "Category not found with ID: " + categoryId
                ));
    }

    /**
     * Trims whitespace, collapses repeated spaces, and rejects empty names.
     */
    private String normalizeName(String categoryName) {

        String normalized = categoryName.trim().replaceAll("\\s+", " ");

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be blank");
        }

        return normalized;
    }

    /**
     * Converts the JPA entity into the API response DTO.
     */
    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getCategoryId(),
                category.getCategoryName()
        );
    }
}
