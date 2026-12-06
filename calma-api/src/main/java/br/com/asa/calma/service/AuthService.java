package br.com.asa.calma.service;

import br.com.asa.calma.domain.AppUser;
import br.com.asa.calma.domain.UserRole;
import br.com.asa.calma.repo.AppUserRepository;
import br.com.asa.calma.repo.TermsAcceptanceRepository;
import br.com.asa.calma.security.JwtService;
import br.com.asa.calma.security.UserPrincipal;
import br.com.asa.calma.web.dto.AuthDtos.AuthResponse;
import br.com.asa.calma.web.dto.AuthDtos.LoginRequest;
import br.com.asa.calma.web.dto.AuthDtos.RegisterRequest;
import br.com.asa.calma.web.dto.AuthDtos.UserResponse;
import br.com.asa.calma.web.error.ApiException;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private final AppUserRepository userRepository;
  private final TermsAcceptanceRepository termsRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final String termsVersion;

  public AuthService(
      AppUserRepository userRepository,
      TermsAcceptanceRepository termsRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      @Value("${calma.terms-version}") String termsVersion) {
    this.userRepository = userRepository;
    this.termsRepository = termsRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.termsVersion = termsVersion;
  }

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    String email = request.email().trim().toLowerCase();
    if (userRepository.existsByEmailIgnoreCase(email)) {
      throw new ApiException(HttpStatus.CONFLICT, "Email já cadastrado");
    }
    Instant now = Instant.now();
    AppUser user = new AppUser();
    user.setEmail(email);
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setName(request.name() == null || request.name().isBlank() ? null : request.name().trim());
    user.setRole(UserRole.therapist);
    user.setCreatedAt(now);
    user.setUpdatedAt(now);
    userRepository.save(user);
    return toAuthResponse(user);
  }

  @Transactional(readOnly = true)
  public AuthResponse login(LoginRequest request) {
    String email = request.email() == null ? "" : request.email().trim();
    String password = request.password() == null ? "" : request.password();
    AppUser user =
        userRepository
            .findByEmailIgnoreCaseAndDeletedAtIsNull(email)
            .orElseThrow(
                () -> new ApiException(HttpStatus.UNAUTHORIZED, "Email ou senha inválidos"));
    if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Email ou senha inválidos");
    }
    return toAuthResponse(user);
  }

  @Transactional(readOnly = true)
  public UserResponse me(UserPrincipal principal) {
    AppUser user =
        userRepository
            .findById(principal.getId())
            .filter(AppUser::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuário inválido"));
    return toUserResponse(user);
  }

  private AuthResponse toAuthResponse(AppUser user) {
    return new AuthResponse(
        jwtService.generateToken(UserPrincipal.from(user)), toUserResponse(user));
  }

  private UserResponse toUserResponse(AppUser user) {
    boolean accepted = termsRepository.existsByUserIdAndTermsVersion(user.getId(), termsVersion);
    return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole(), accepted);
  }
}
