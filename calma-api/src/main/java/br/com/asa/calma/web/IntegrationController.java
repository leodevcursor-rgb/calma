package br.com.asa.calma.web;

import br.com.asa.calma.service.AuthService;
import br.com.asa.calma.web.dto.AuthDtos.AccountRequest;
import br.com.asa.calma.web.dto.AuthDtos.AccountResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Uso exclusivo da loja: cria/atualiza a conta de quem comprou e devolve o token de acesso. */
@RestController
@RequestMapping("/api/v1/internal")
public class IntegrationController {

  private final AuthService authService;

  public IntegrationController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/accounts")
  public AccountResponse ensureAccount(@Valid @RequestBody AccountRequest request) {
    return authService.ensureTrilhasAccount(request);
  }
}
