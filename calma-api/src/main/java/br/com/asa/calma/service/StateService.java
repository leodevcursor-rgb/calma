package br.com.asa.calma.service;

import br.com.asa.calma.domain.AppUser;
import br.com.asa.calma.domain.UserState;
import br.com.asa.calma.repo.AppUserRepository;
import br.com.asa.calma.repo.UserStateRepository;
import br.com.asa.calma.web.error.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StateService {

  private final UserStateRepository stateRepository;
  private final AppUserRepository userRepository;

  public StateService(UserStateRepository stateRepository, AppUserRepository userRepository) {
    this.stateRepository = stateRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public JsonNode get(UUID userId) {
    return getOrCreate(userId).getState();
  }

  @Transactional
  public JsonNode put(UUID userId, JsonNode state) {
    if (state == null || !state.isObject()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "O estado deve ser um objeto JSON");
    }
    UserState entity = getOrCreate(userId);
    entity.setState(state);
    entity.setUpdatedAt(Instant.now());
    stateRepository.save(entity);
    return entity.getState();
  }

  private UserState getOrCreate(UUID userId) {
    return stateRepository
        .findById(userId)
        .orElseGet(
            () -> {
              AppUser user =
                  userRepository
                      .findById(userId)
                      .filter(AppUser::isActive)
                      .orElseThrow(
                          () -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuário inválido"));
              UserState s = new UserState();
              s.setUser(user);
              s.setState(JsonNodeFactory.instance.objectNode());
              s.setUpdatedAt(Instant.now());
              return stateRepository.save(s);
            });
  }
}
