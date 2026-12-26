package br.com.asa.calma.service;

import br.com.asa.calma.domain.AppUser;
import br.com.asa.calma.domain.UserRole;
import br.com.asa.calma.repo.AppUserRepository;
import br.com.asa.calma.repo.TermsAcceptanceRepository;
import br.com.asa.calma.security.JwtService;
import br.com.asa.calma.security.UserPrincipal;
import br.com.asa.calma.web.dto.AuthDtos.AccountRequest;
import br.com.asa.calma.web.dto.AuthDtos.AccountResponse;
import br.com.asa.calma.web.dto.AuthDtos.AuthResponse;
import br.com.asa.calma.web.dto.AuthDtos.LoginRequest;
import br.com.asa.calma.web.dto.AuthDtos.RegisterRequest;
import br.com.asa.calma.web.dto.AuthDtos.UserResponse;
import br.com.asa.calma.web.error.ApiException;
import java.time.Instant;
import java.util.UUID;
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

  @Transactional
  public AccountResponse ensureTrilhasAccount(AccountRequest request) {
    String email = request.email().trim().toLowerCase();
    String hash = request.passwordHash();
    if (hash != null && !hash.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "passwordHash inválido");
    }
    var existing = userRepository.findAllByEmailIgnoreCase(email);
    boolean created = existing.isEmpty();
    AppUser user;
    if (created) {
      Instant now = Instant.now();
      user = new AppUser();
      user.setEmail(email);
      user.setPasswordHash(
          hash != null ? hash : passwordEncoder.encode(UUID.randomUUID().toString()));
      user.setName(request.name() == null || request.name().isBlank() ? null : request.name().trim());
      user.setRole(UserRole.therapist);
      user.setCreatedAt(now);
      user.setUpdatedAt(now);
      userRepository.save(user);
    } else {
      user =
          existing.stream()
              .filter(u -> u.isActive() && u.getRole() == UserRole.therapist)
              .findFirst()
              .orElseThrow(
                  () -> new ApiException(HttpStatus.CONFLICT, "E-mail em uso por outra conta"));
      if (hash != null && !hash.equals(user.getPasswordHash())) {
        user.setPasswordHash(hash);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
      }
      if ((user.getName() == null || user.getName().isBlank())
          && request.name() != null
          && !request.name().isBlank()) {
        user.setName(request.name().trim());
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
      }
    }
    AuthResponse auth = toAuthResponse(user);
    return new AccountResponse(auth.token(), auth.user(), created);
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
