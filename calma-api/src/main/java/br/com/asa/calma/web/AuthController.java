package br.com.asa.calma.web;

import br.com.asa.calma.security.SecurityUtils;
import br.com.asa.calma.service.AuthService;
import br.com.asa.calma.web.dto.AuthDtos.AuthResponse;
import br.com.asa.calma.web.dto.AuthDtos.LoginRequest;
import br.com.asa.calma.web.dto.AuthDtos.RegisterRequest;
import br.com.asa.calma.web.dto.AuthDtos.UserResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/auth/register")
  public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/auth/login")
  public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @GetMapping("/me")
  public UserResponse me() {
    return authService.me(SecurityUtils.currentUser());
  }
}
