package world.betterserver.server.controller.minecraft;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import world.betterserver.server.model.dto.request.minecraft.RCONRequest;
import world.betterserver.server.service.minecraft.RconService;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class MinecraftController implements MinecraftControllerTemplate {

    private final RconService rconService;
    private final Environment environment;

    @Value("${minecraft.pm2-name}")
    private String mcServerPm2Name;

    @Override
    public ResponseEntity<?> stopMCServer() {
        return this.mcServerPowerOperation(PowerOperation.STOP);
    }

    @Override
    public ResponseEntity<?> startMCServer() {
        return this.mcServerPowerOperation(PowerOperation.START);
    }

    @Override
    public ResponseEntity<?> restartMCServer() {
        return this.mcServerPowerOperation(PowerOperation.RESTART);
    }

    @Override
    public ResponseEntity<?> doRCON(@NonNull RCONRequest request) {

        //this method already has @PreAuthenticate so we know a user calling it must be a dev

        try {
            this.rconService.run(request.command());
            return ResponseEntity.ok().build();
        }
        catch (IOException e) {
            System.err.println("Could not run RCON command: " + request.command());
            if (e.getMessage().contains("production")) {
                return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body("Cannot use RCON when not in a production environment");
            }
            else return ResponseEntity.badRequest().body("Unable to run that command");
        }
    }

    private enum PowerOperation {START, STOP, RESTART};

    private ResponseEntity<?> mcServerPowerOperation(PowerOperation operation) {
        if (!this.environment.matchesProfiles("prod")) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body("Cannot control MC server if not in production environment");
        }

        String opString = operation.toString().toLowerCase();
        String errorMessage = "Failed to " + opString + " Minecraft server";

        ProcessBuilder processBuilder = new ProcessBuilder("pm2", opString, this.mcServerPm2Name);
        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                return ResponseEntity.internalServerError().body(errorMessage);
            }
            else return ResponseEntity.ok().build();
        }
        catch (IOException | InterruptedException e) {
            System.err.println(e.getMessage());
            return ResponseEntity.badRequest().body(errorMessage);
        }
    }
}
