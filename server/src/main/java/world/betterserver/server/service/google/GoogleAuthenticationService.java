package world.betterserver.server.service.google;

import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.exceptions.InvalidTokenException;
import org.hibernate.validator.internal.constraintvalidators.bv.EmailValidator;
import org.jspecify.annotations.NonNull;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import world.betterserver.server.model.dto.request.auth.GoogleLoginRequest;
import world.betterserver.server.model.entity.user.User;
import world.betterserver.server.model.entity.user.UserRepository;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class GoogleAuthenticationService {

    private static final String googleTokenUrlBase = "https://oauth2.googleapis.com/tokeninfo?id_token=";

    private final UserRepository userRepository;

    public User createNewGoogleUser(String token) throws InvalidTokenException {
        Map<String, Object> tokenInfo = this.parseToken(token);
        if (tokenInfo == null) {
            throw new InvalidTokenException();
        }

        String email = (String) tokenInfo.get("email");
        String imageURL = (String) tokenInfo.get("picture");

        User newUser = new User(email, null, imageURL);
        newUser.setGoogleUser(true);
        return newUser;
    }

    public String extractEmailFromToken(String token) throws InvalidTokenException {
        Map<String, Object> tokenInfo = this.parseToken(token);
        if (tokenInfo == null) {
            throw new InvalidTokenException();
        }
        return (String) tokenInfo.get("email");
    }

    public boolean isExistingGoogleUser(String email) {
        EmailValidator emailValidator = new EmailValidator();
        boolean isValidEmail = emailValidator.isValid(email, null);

        return isValidEmail && this.userRepository.existsByUsername(email);
    }

    public boolean isExistingGoogleUser(@NonNull User user) {
        return this.isExistingGoogleUser(user.getUsername());
    }

    public boolean isExistingGoogleUser(@NonNull GoogleLoginRequest request) throws InvalidTokenException {
        Map<String, Object> tokenInfo = this.parseToken(request.idToken());
        if (tokenInfo == null) {
            throw new InvalidTokenException();
        }
        String email = (String) tokenInfo.get("email");
        return this.isExistingGoogleUser(email);
    }

    private Map<String, Object> parseToken(String token) {
        String googleTokenInfoUrl = googleTokenUrlBase + token;
        WebClient webClient = WebClient.builder().build();
        return webClient.get()
                .uri(googleTokenInfoUrl)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();
    }
}
