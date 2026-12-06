package br.com.asa.calma.config;

import br.com.asa.calma.domain.AppUser;
import br.com.asa.calma.domain.UserRole;
import br.com.asa.calma.repo.AppUserRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria demo@asa.local / demo1234 se não existir. Ativo só com calma.demo-user.enabled=true. */
@Component
@ConditionalOnProperty(prefix = "calma.demo-user", name = "enabled", havingValue = "true")
public class DemoUserRunner implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(DemoUserRunner.class);
  private static final String EMAIL = "demo@asa.local";
  private static final String PASSWORD = "demo1234";

  private final AppUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public DemoUserRunner(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (userRepository.existsByEmailIgnoreCase(EMAIL)) {
      return;
    }
    Instant now = Instant.now();
    AppUser user = new AppUser();
    user.setEmail(EMAIL);
    user.setPasswordHash(passwordEncoder.encode(PASSWORD));
    user.setName("Demo");
    user.setRole(UserRole.therapist);
    user.setCreatedAt(now);
    user.setUpdatedAt(now);
    userRepository.save(user);
    log.info("Demo user created: {}", EMAIL);
  }
}
