package br.com.asa.calma.web;

import br.com.asa.calma.security.SecurityUtils;
import br.com.asa.calma.service.StateService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me/state")
public class MeStateController {

  private final StateService stateService;

  public MeStateController(StateService stateService) {
    this.stateService = stateService;
  }

  @GetMapping
  public JsonNode get() {
    return stateService.get(SecurityUtils.currentUserId());
  }

  @PutMapping
  public JsonNode put(@RequestBody JsonNode state) {
    return stateService.put(SecurityUtils.currentUserId(), state);
  }
}
