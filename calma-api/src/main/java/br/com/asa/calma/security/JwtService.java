package br.com.asa.calma.security;

import br.com.asa.calma.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  private final JwtProperties properties;
  private final SecretKey key;

  public JwtService(JwtProperties properties) {
    this.properties = properties;
    String secret = properties.getSecret();
    byte[] bytes = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
    if (bytes.length < 32) {
      throw new IllegalStateException("CALMA_JWT_SECRET must be at least 32 characters");
    }
    this.key = Keys.hmacShaKeyFor(bytes);
  }

  public String generateToken(UserPrincipal principal) {
    Date now = new Date();
    Date exp = new Date(now.getTime() + properties.getExpirationMs());
    return Jwts.builder()
        .subject(principal.getId().toString())
        .claim("email", principal.getUsername())
        .claim("role", principal.getRole().name())
        .issuedAt(now)
        .expiration(exp)
        .signWith(key, Jwts.SIG.HS256)
        .compact();
  }

  public UUID parseUserId(String token) {
    return UUID.fromString(parseClaims(token).getSubject());
  }

  public String parseEmail(String token) {
    return parseClaims(token).get("email", String.class);
  }

  public String parseRole(String token) {
    return parseClaims(token).get("role", String.class);
  }

  public boolean isValid(String token) {
    try {
      parseClaims(token);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  private Claims parseClaims(String token) {
    return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
  }
}
