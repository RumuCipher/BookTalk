
package rumu.booktalk.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * Authenticates incoming HTTP requests using JWT Bearer tokens.
 * Validates the token, extracts the user's identity and role,
 * and establishes authentication in the Spring SecurityContext.
 * Requests without valid tokens continue through the filter chain
 * without authentication.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    // Only roles currently supported by BookTalk are accepted.
    private static final Set<String> ALLOWED_ROLES = Set.of("USER", "ADMIN");

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Extracts and validates a Bearer token, then establishes
     * the authenticated user's identity in the SecurityContext.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Read the Authorization header.
        String authorizationHeader = request.getHeader("Authorization");

        // Continue without authentication if no Bearer token is supplied.
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        // Extract the JWT after the Bearer prefix.
        String token = authorizationHeader.substring(BEARER_PREFIX.length());

        try {
            // Validate the token and retrieve its claims.
            Claims claims = jwtService.validateToken(token);

            // Extract the user ID and role from the validated claims.
            String userId = claims.getSubject();
            String role = claims.get("role", String.class);

            // Ensure the required claims are present and the role is supported.
            if (userId == null || userId.isBlank() ||
                    role == null || !ALLOWED_ROLES.contains(role)) {

                SecurityContextHolder.clearContext();

            } else {
                // Convert the role into a Spring Security authority.
                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + role);

                // Create an authenticated Authentication object.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of(authority)
                        );

                // Store the authenticated user for the current request.
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

        } catch (JwtException | IllegalArgumentException exception) {

            // Invalid tokens must not establish authentication.
            SecurityContextHolder.clearContext();
        }

        // Continue the filter chain outside the try-catch block.
        filterChain.doFilter(request, response);
    }
}
