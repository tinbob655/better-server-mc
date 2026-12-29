package world.betterserver.server.service.minecraft;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;
import world.betterserver.server.model.entity.mcLink.McLink;
import world.betterserver.server.model.entity.mcLink.McLinkRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class WhitelistService {

    private static final Pattern JAVA_NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final Pattern GAMERTAG = Pattern.compile("[A-Za-z0-9 ]{1,16}");

    private final McLinkRepository links;
    private final RconService rcon;
    private final RestClient playerDb;

    //have to use a constructor to have qualifier
    public WhitelistService(McLinkRepository links, RconService rcon,
                            @Qualifier("playerDbRestClient") RestClient playerDb) {
        this.links = links;
        this.rcon = rcon;
        this.playerDb = playerDb;
    }

    public synchronized String add(String discordId, String input, boolean bedrock) {
        String name = input.strip().replace("#", "");
        if (!(bedrock ? GAMERTAG : JAVA_NAME).matcher(name).matches()) {
            return "That doesn't look like a valid username";
        }

        String gameName = name;

        //deal with floodgate
        if (bedrock) {
            gameName = "." + name.replace(' ', '_');
            gameName = gameName.substring(0, Math.min(16, gameName.length()));
        }

        //make sure the account is not already claimed
        Optional<McLink> claimed = this.links.findByGameNameIgnoreCase(gameName);
        if (claimed.isPresent() && !claimed.get().getDiscordId().equals(discordId)) {
            return "Someone else has already registered that account";
        }

        //register the account
        try {
            String whitelistId = name;
            String reply;
            if (bedrock) {
                whitelistId = this.findBedrockUuid(name).toString();
                reply = this.rcon.run("fwhitelist add " + whitelistId);
            }
            else {
                reply = this.rcon.run("whitelist add " + name);
            }
            System.out.println("RCON reply: " + reply);

            boolean worked = bedrock
                    ? !reply.contains("Unknown or incomplete command")
                    : reply.startsWith("Added") || reply.contains("already whitelisted");
            if (!worked) return "The Minecraft server said: " + reply;

            McLink link = this.links.findByDiscordIdAndBedrock(discordId, bedrock).orElseGet(McLink::new);
            if (link.getId() != null && !link.getGameName().equalsIgnoreCase(gameName)) this.revoke(link);

            link.setDiscordId(discordId);
            link.setBedrock(bedrock);
            link.setGameName(gameName);
            link.setWhitelistId(whitelistId);
            this.links.save(link);

            return "Done! They can join at play.better-server.com";
        }
        catch (RestClientException e) {
            return "Could not find that gamertag. Please check spelling and try again";
        }
        catch (IOException e) {
            System.err.println("Whitelist failed: " + e.getMessage());
            return "The Minecraft server isn't reachable at the moment, please try again later";
        }
    }

    public synchronized void removeAll(String discordId) {
        for (McLink link : this.links.findAllByDiscordId(discordId)) {
            try {
                this.revoke(link);
                this.links.delete(link);
            }
            catch (IOException e) {
                System.err.println("Could not remove" + link.getGameName() + ": " + e.getMessage());
            }
        }
    }

    public List<String> registeredDiscordIds() {
        return this.links.findAll().stream()
                .map(McLink::getDiscordId)
                .distinct()
                .toList();
    }

    private void revoke(@NonNull McLink link) throws IOException {
        String command = link.isBedrock() ? "fwhitelist" : "whitelist";
        this.rcon.run(command + " remove " + link.getWhitelistId());
        this.rcon.run("kick " + link.getGameName());
    }

    private @NonNull UUID findBedrockUuid(String gamertag) {
        JsonNode body = this.playerDb.get()
                .uri("/api/player/xbox/{name}", gamertag)
                .header("User-Agent", "better-server.com")
                .retrieve()
                .body(JsonNode.class);


        if (body == null) throw new RestClientException("Empty response from PlayerDB");
        long xuid = Long.parseLong(body.path("data").path("player").path("id").asString());
        return new UUID(0, xuid);
    }
}
