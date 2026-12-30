package world.betterserver.server.service.serverStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import world.betterserver.server.model.dto.response.serverStatus.ServerStatusMessage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;


@Service
@RequiredArgsConstructor
public class ServerStatusService {

    private static final Duration GRACE = Duration.ofSeconds(30);

    private final MinecraftPinger pinger;
    private final Environment environment;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${minecraft.pm2-name}")
    private String pm2Name;

    private volatile ServerStatusMessage current; //will be null when not known yet
    private Instant lastSeenUp = Instant.now();

    public ServerStatusMessage current() {
        return this.current;
    }

    public ServerStatusMessage refresh() {
        try {
            this.current = this.pinger.ping();
            this.lastSeenUp = Instant.now();
        }
        catch (IOException | RuntimeException e) {

            //use pm2 as a fallback if the ping fails
            boolean graceOver = Duration.between(this.lastSeenUp, Instant.now()).compareTo(GRACE) > 0;
            if (graceOver || this.isStoppedInPm2()) this.current = ServerStatusMessage.offline();
        }
        return this.current;
    }

    private boolean isStoppedInPm2() {

        //we can only interact with pm2 in prod
        if (!this.environment.matchesProfiles("prod")) return false;

        try {
            Process process = new ProcessBuilder("pm2", "jlist")
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            process.waitFor();

            //skip any warnings pm2 prints before the JSON we care about
            String json = output.lines().filter(line -> line.startsWith("[{")).findFirst().orElse("[]");

            for (JsonNode app : this.objectMapper.readTree(json)) {
                if (app.path("name").asString("").equals(this.pm2Name)) {
                    String status = app.path("pm2_env").path("status").asString("");
                    return status.equals("stopped") || status.equals("stopping") || status.equals("errored");
                }
            }
        }
        catch (IOException | JacksonException e) {
            System.err.println("pm2 status check failed: " + e.getMessage());
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return false; //if we don't know, don't claim the server is stopped
    }
}