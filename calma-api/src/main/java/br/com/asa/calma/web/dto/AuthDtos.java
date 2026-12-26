package br.com.asa.calma.web.dto;

import br.com.asa.calma.domain.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class AuthDtos {

  private AuthDtos() {}

  public record RegisterRequest(
      @NotBlank(message = "Informe o email") @Email(message = "Email inválido") String email,
      @NotBlank(message = "Informe a senha")
          @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres")
          String password,
      String name) {}

  public record LoginRequest(
      @NotBlank(message = "Informe o email") String email,
      @NotBlank(message = "Informe a senha") String password) {}

  public record UserResponse(
      UUID id, String email, String name, UserRole role, boolean termsAccepted) {}

  public record AuthResponse(String token, UserResponse user) {}

  /** Pedido da loja Trilhas. {@code passwordHash} (BCrypt) nulo mantém a senha atual. */
  public record AccountRequest(
      @NotBlank @Email String email, String name, String passwordHash) {}

  public record AccountResponse(String token, UserResponse user, boolean created) {}
}
