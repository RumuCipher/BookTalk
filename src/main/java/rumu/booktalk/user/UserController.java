
package rumu.booktalk.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles endpoints related to the currently authenticated user.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    /**
     * Returns the ID and role of the authenticated user.
     */
    @GetMapping("/me")
    public CurrentUserResponse getCurrentUser() {

        // Retrieve the current authentication from Spring Security.
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // The principal is the user ID established by the JWT filter.
        String userId = authentication.getName();

        // Extract the role from the user's granted authorities.
        String role = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user has no role")
                );

        return new CurrentUserResponse(userId, role);
    }
}
