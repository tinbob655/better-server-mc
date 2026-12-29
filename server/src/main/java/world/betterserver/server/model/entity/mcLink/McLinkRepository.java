package world.betterserver.server.model.entity.mcLink;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface McLinkRepository extends JpaRepository<McLink, Long> {
    Optional<McLink> findByDiscordIdAndBedrock(String discordId, boolean bedrock);
    Optional<McLink> findByGameNameIgnoreCase(String gameName);
    List<McLink> findAllByDiscordId(String discordId);
}
