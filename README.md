# BookTalk

A Spring Boot bookstore backend application.

## Database Setup

BookTalk uses PostgreSQL as its database.

### Category Name Uniqueness

Category names must be unique no matter if they are written with letters or lowercase letters. For example, `Fantasy`, `fantasy` and `FANTASY` are seen as the name.

This rule is followed in two ways:

- **Application level:** The service checks for existing category names using a query that does not care about the case.

- **Database level:** A PostgreSQL functional unique index stops category names, even when multiple people try to add the same name at the same time.

The database index is written as:

```sql

CREATE UNIQUE INDEX uk_categories_name_lower

ON categories (LOWER(category_name));

```

### Applying the Database Constraint

The SQL script is kept by hand at:

`src/main/resources/db/manual/V1__unique_category_name.sql`

**Important:** This script is not run automatically by Spring Boot or Hibernate.

When setting up a database, run this SQL script after creating the `categories` table. The index needs to be present in every place where BookTalk is used, including development, testing and production environments.

### Database Migration Plan

Database schema changes are handled by hand now.

Before deployment, Flyway will be added to manage database migrations. This will make sure that all needed changes to the database schema, including the category name uniqueness index, are done the way and automatically in all environments.

Until Flyway is set up, the SQL script needs to be run by hand on every database.
