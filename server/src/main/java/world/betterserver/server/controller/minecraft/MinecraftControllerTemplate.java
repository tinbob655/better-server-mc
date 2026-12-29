package world.betterserver.server.controller.minecraft;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import world.betterserver.server.model.dto.request.minecraft.RCONRequest;

@RequestMapping("/api/minecraft")
public interface MinecraftControllerTemplate {

    @PostMapping("/server/stop")
    @PreAuthorize("hasAuthority('DEV')")
    ResponseEntity<?> stopMCServer();

    @PostMapping("/server/start")
    @PreAuthorize("hasAuthority('DEV')")
    ResponseEntity<?> startMCServer();

    @PostMapping("/server/restart")
    @PreAuthorize("hasAuthority('DEV')")
    ResponseEntity<?> restartMCServer();

    @PostMapping("/RCON")
    @PreAuthorize("hasAuthority('DEV')")
    ResponseEntity<?> doRCON(@RequestBody @Valid RCONRequest request);
}
