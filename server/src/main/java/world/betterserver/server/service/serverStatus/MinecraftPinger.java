package world.betterserver.server.service.serverStatus;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import world.betterserver.server.model.dto.response.serverStatus.ServerStatusMessage;
import world.betterserver.server.service.sanitiser.MCSanitiser;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MinecraftPinger {

    private static final int TIMEOUT_MS = 3000;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final MCSanitiser sanitiser;

    @Value("${minecraft.server.host:localhost}")
    private String host;

    @Value("${minecraft.server.port:25565}")
    private int port;

    public ServerStatusMessage ping() throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(this.host, this.port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            OutputStream out = socket.getOutputStream();

            //handshake
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            DataOutputStream handshake = new DataOutputStream(buffer);
            byte[] hostBytes = this.host.getBytes(StandardCharsets.UTF_8);
            handshake.writeByte(0);     //packet id
            this.writeVarInt(handshake, -1);    //specify we can do any protocol version
            this.writeVarInt(handshake, hostBytes.length);
            handshake.write(hostBytes);
            handshake.writeShort(this.port);
            this.writeVarInt(handshake, 1);

            this.writeVarInt(out, buffer.size());
            buffer.writeTo(out);
            out.write(new byte[]{1, 0});    //status request
            out.flush();

            this.readVarInt(in);    //packet length
            this.readVarInt(in);    //packet id
            int length = this.readVarInt(in);
            if (length < 0 || length > 1_000_000) throw new IOException("Bad status length");
            byte[] json = new byte[length];
            in.readFully(json);

            String stringifiedJson = new String(json, StandardCharsets.UTF_8);
            JsonNode data = this.objectMapper.readTree(stringifiedJson);
            return this.toMessage(data);
        }
    }

    //creates our server status DTO from the message we get
    @Contract("_ -> new")
    private @NonNull ServerStatusMessage toMessage(@NonNull JsonNode root) {
        JsonNode version = root.path("version");
        JsonNode players = root.path("players");

        List<ServerStatusMessage.Player> playerList = new LinkedList<>();
        for (JsonNode p : players.path("sample")) {
            playerList.add(
                    new ServerStatusMessage.Player(
                            p.path("id").asString(""),
                            this.sanitiser.sanitise(p.path("name").asString(""))
                    )
            );
        }
        playerList.sort(Comparator.comparing(ServerStatusMessage.Player::nameClean));

        return new ServerStatusMessage(
                true,
                System.currentTimeMillis(),
                new ServerStatusMessage.Version(
                        this.sanitiser.sanitise(version.path("name").asString("")),
                        version.path("protocol").asInt(0)
                ),
                new ServerStatusMessage.Players(
                        players.path("online").asInt(0),
                        players.path("max").asInt(0),
                        playerList
                ),
                new ServerStatusMessage.Motd(this.sanitiser.sanitise(this.flatten(root.path("description")))),
                root.path("favicon").asString("")
        );
    }

    //Minecraft uses a strange variable length integer format. Helpers to write / read it
    private void writeVarInt(OutputStream out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.write(value);
    }
    private int readVarInt(DataInputStream in) throws IOException {
        int value = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            int b = in.readByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return value;
        }
        throw new IOException("VarInt too long");
    }

    //the Minecraft MOTD can be a straight string or nested text
    private String flatten(@NonNull JsonNode node) {
        if (node.isString()) return node.asString("");

        StringBuilder text = new StringBuilder(node.path("text").asString(""));
        for (JsonNode child : node.isArray() ? node : node.path("extra")) {
            text.append(this.flatten(child));
        }
        return text.toString();
    }
}
