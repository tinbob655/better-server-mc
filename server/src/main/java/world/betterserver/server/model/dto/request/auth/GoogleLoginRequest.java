package world.betterserver.server.model.dto.request.auth;

import jakarta.validation.constraints.NotBlank;

public record GoogleLoginRequest(
        @NotBlank(message = "ID token is required to log in with Google")
        String idToken,

        @NotBlank(message = "Discord ticket is required")
        String discordTicket
) {
}
