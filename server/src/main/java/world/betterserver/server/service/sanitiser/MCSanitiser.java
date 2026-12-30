package world.betterserver.server.service.sanitiser;

import org.jetbrains.annotations.Contract;
import org.springframework.stereotype.Service;

@Service
public class MCSanitiser implements Sanitiser {

    @Override
    @Contract(pure = true)
    public String sanitise(String text) {
        return text.replaceAll("§[0-9a-fk-or]", "");    //this regex removes Minecraft formatting
    }
}
