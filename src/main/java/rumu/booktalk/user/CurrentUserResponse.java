package rumu.booktalk.user;

/**
 * Represents the identity and role of the currently authenticated user.
 */
public record CurrentUserResponse(
        String userId,
        String role
) {
}
