package rumu.booktalk.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;

        // Decode the Base64 secret string into raw cryptographic bytes once on startup
        byte[] keyBytes = Base64.getDecoder().decode(jwtProperties.secret());

        // Generate a secure SecretKey object recognized by JJWT for HMAC-SHA algorithms
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a signed JWT token for an authenticated user.
     *
     * @param userId The unique user identifier (stored in 'sub')
     * @param role   The user's role (stored in custom claims)
     * @return A compact, URL-safe JWT string
     */
    public String generateToken(String userId, String role) {

        Date now = new Date();
        // Convert expirationSeconds into milliseconds
        long expirationMillis = jwtProperties.expirationSeconds() * 1000;
        Date expiryDate = new Date(now.getTime() + expirationMillis);

        return Jwts.builder()
                .subject(userId)
                .issuer(jwtProperties.issuer())
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Parses and validates a JWT, then returns its claims.
     *
     * Signature, expiration and required issuer are verified
     * before the claims are returned.
     *
     * @param token the JWT string received from the client
     * @return validated JWT claims
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    public Claims validateToken(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(jwtProperties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
