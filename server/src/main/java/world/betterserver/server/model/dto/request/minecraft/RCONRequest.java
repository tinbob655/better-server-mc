package world.betterserver.server.model.dto.request.minecraft;

import jakarta.validation.constraints.NotBlank;

public record RCONRequest(
        @NotBlank(message = "Command must be present")
        String command
) {
}
