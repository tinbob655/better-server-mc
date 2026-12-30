package world.betterserver.server.model.entity.user;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name="users", indexes = @Index(columnList = "google_sub", unique = true))
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String passwordHash;

    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean isGoogleUser = false;

    @Column(name = "google_sub")
    private String googleSub;

    @Column
    private String profilePictureFileName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Permission permission = Permission.DEFAULT;

    protected User() {}

    public User(String username, String passwordHash, String profilePictureFileName) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.profilePictureFileName = profilePictureFileName;
    }
}
