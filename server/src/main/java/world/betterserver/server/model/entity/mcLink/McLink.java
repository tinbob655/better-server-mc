package world.betterserver.server.model.entity.mcLink;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "mc_link", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"discord_id", "bedrock"}),
        @UniqueConstraint(columnNames = {"game_name"})
})
@Data
public class McLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String discordId;

    @Column(nullable = false)
    private boolean bedrock;

    @Column(nullable = false)
    private String gameName; //name shown in MC

    @Column(nullable = false)
    private String whitelistId; //what the MC whitelist command will need
}
