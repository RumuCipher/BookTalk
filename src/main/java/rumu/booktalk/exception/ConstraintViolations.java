package rumu.booktalk.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Identifies which named database constraint caused an integrity failure,
 * so only recognized violations are translated into domain exceptions.
 */
public final class ConstraintViolations {

    private ConstraintViolations() {
    }

    public static boolean isViolationOf(
            DataIntegrityViolationException exception,
            String constraintName) {

        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation) {
                return constraintName.equals(violation.getConstraintName());
            }
            cause = cause.getCause();
        }

        return false;
    }
}