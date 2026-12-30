package world.betterserver.server.model.entity.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByGoogleSub(String googleSub);
    boolean existsByUsername(String username);

    long deleteByUsername(String username);
}
