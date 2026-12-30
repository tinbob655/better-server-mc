package world.betterserver.server.service.google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import world.betterserver.server.model.entity.user.User;
import world.betterserver.server.model.entity.user.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class GoogleAuthenticationService {

    private static final List<String> ISSUERS = List.of("https://accounts.google.com", "accounts.google.com");

    private final UserRepository userRepository;
    private final NimbusJwtDecoder decoder;

    public GoogleAuthenticationService(UserRepository userRepository,
                                       @Value("${google.client-id}") String clientId) {
        this.userRepository = userRepository;
        this.decoder = NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();
        this.decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                new JwtClaimValidator<Object>("iss", iss -> iss != null && ISSUERS.contains(iss.toString())),
                new JwtClaimValidator<List<String>>("aud", aud -> aud != null && aud.contains(clientId))
        ));
    }

    //throws JwtException if the token is forged, expired or meant for another app
    public Jwt verify(String idToken) {
        return this.decoder.decode(idToken);
    }

    public Optional<User> findUser(Jwt token) {
        return this.userRepository.findByGoogleSub(token.getSubject());
    }

    public User createUser(Jwt token) {
        String username = this.freeUsername(
                token.getClaimAsString("given_name"),
                token.getClaimAsString("family_name")
        );
        User user = new User(username, null, token.getClaimAsString("picture"));
        user.setGoogleUser(true);
        user.setGoogleSub(token.getSubject());
        return this.userRepository.save(user);
    }

    private String freeUsername(String firstName, String surname) {
        //some Google accounts have no surname
        String fullName = (firstName == null ? "" : firstName) +  ' ' + (surname == null ? "" : surname);

        //keep letters (including accented ones), numbers and underscores
        String base = fullName.replaceAll("[^\\p{L}\\p{N}_ ]", "").strip();
        if (base.length() < 3) base = "Player";
        base = base.substring(0, Math.min(base.length(), 28)).strip();   //leave room for a number

        //add a number until the name is unused
        String candidate = base;
        for (int i = 2; this.userRepository.existsByUsername(candidate); i++) {
            candidate = base + i;
        }
        return candidate;
    }
}