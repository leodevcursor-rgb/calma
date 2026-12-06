package br.com.asa.calma.repo;

import br.com.asa.calma.domain.UserState;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStateRepository extends JpaRepository<UserState, UUID> {}
