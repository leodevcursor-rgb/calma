package br.com.asa.calma.repo;

import br.com.asa.calma.domain.AppUser;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

  Optional<AppUser> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);

  boolean existsByEmailIgnoreCase(String email);

  /** Inclui excluídos: o e-mail continua ocupado no banco. */
  List<AppUser> findAllByEmailIgnoreCase(String email);
}
