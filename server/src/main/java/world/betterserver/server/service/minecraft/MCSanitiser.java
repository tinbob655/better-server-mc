package world.betterserver.server.service.minecraft;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

@Service
public class MCSanitiser {

    //remove MC colour codes
    @Contract(pure = true)
    public @NonNull String clean(@NonNull String text) {
        return text.replaceAll("§[0-9a-fk-or]", "");    //this regex removes Minecraft formatting
    }
}
