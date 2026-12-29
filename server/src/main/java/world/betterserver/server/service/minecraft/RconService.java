package world.betterserver.server.service.minecraft;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class RconService {

    private final Environment environment;

    private static final int AUTH = 3;
    private static final int COMMAND = 2;

    @Value("${minecraft.rcon.host}")
    private String host;

    @Value("${minecraft.rcon.port}")
    private int port;

    @Value("${minecraft.rcon.password}")
    private String password;

    private record Packet(int id, String body) {}

    public String run(String command) throws IOException {

        //cannot do RCON if not on the server machine
        if (!environment.matchesProfiles("prod")) {
            throw new IOException("Cannot use RCON when not in a production environment");
        }

        try(Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(this.host, this.port), 3000);
            socket.setSoTimeout(5000);
            DataInputStream in = new DataInputStream(socket.getInputStream());
            OutputStream out = socket.getOutputStream();

            //get authenticated
            this.send(out, AUTH, this.password);
            if (this.read(in).id() == -1) throw new IOException("RCON password rejected");

            //send the command
            System.out.println("Running command: '" + command + "' on MC server");
            this.send(out, COMMAND, command);
            return this.read(in).body();
        }
    }

    private void send(@NonNull OutputStream out, int type, @NonNull String body) throws IOException {
        byte[] text = body.getBytes(StandardCharsets.UTF_8);
        ByteBuffer packet = ByteBuffer.allocate(text.length + 14).order(ByteOrder.LITTLE_ENDIAN);
        packet
                .putInt(text.length + 10)   //length info
                .putInt(1)  //request id info
                .putInt(type)   //type info
                .put(text);     //packet body
        out.write(packet.array());
    }

    @Contract("_ -> new")
    private @NonNull Packet read(@NonNull DataInputStream in) throws IOException {
        byte[] data = new byte[Integer.reverseBytes(in.readInt())];
        in.readFully(data);
        int id = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).getInt();
        return new Packet(id, new String(data, 8, data.length - 10, StandardCharsets.UTF_8));
    }
}
