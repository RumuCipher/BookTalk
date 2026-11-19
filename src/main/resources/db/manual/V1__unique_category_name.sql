
-- Enforce case-insensitive uniqueness for category names.
-- Examples: Fantasy, fantasy, and FANTASY are considered duplicates.

CREATE UNIQUE INDEX uk_categories_name_lower
    ON categories (LOWER(category_name));
