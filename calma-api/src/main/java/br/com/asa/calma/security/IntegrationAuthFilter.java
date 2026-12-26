package br.com.asa.calma.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Autentica a loja Trilhas Clínicas nas rotas {@code /api/v1/internal/**}. */
public class IntegrationAuthFilter extends OncePerRequestFilter {

  public static final String HEADER = "X-Trilhas-Secret";

  /** Nulo quando o segredo está vazio ou curto: ninguém entra. */
  private final byte[] expected;

  public IntegrationAuthFilter(String secret) {
    this.expected =
        secret == null || secret.trim().length() < 32
            ? null
            : secret.trim().getBytes(StandardCharsets.UTF_8);
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !request.getRequestURI().startsWith("/api/v1/internal/");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String given = request.getHeader(HEADER);
    if (expected != null
        && given != null
        && MessageDigest.isEqual(given.getBytes(StandardCharsets.UTF_8), expected)) {
      var auth =
          new UsernamePasswordAuthenticationToken(
              "trilhas", null, List.of(new SimpleGrantedAuthority("ROLE_INTEGRATION")));
      SecurityContextHolder.getContext().setAuthentication(auth);
    }
    chain.doFilter(request, response);
  }
}
