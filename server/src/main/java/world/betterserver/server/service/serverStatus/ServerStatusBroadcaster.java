package world.betterserver.server.service.serverStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import world.betterserver.server.model.dto.response.serverStatus.ServerStatusMessage;

@Service
@RequiredArgsConstructor
public class ServerStatusBroadcaster {

    private final ServerStatusService statusService;
    private final ServerStatusWebsocket serverStatusWebsocket;

    @Scheduled(fixedRateString = "${serverstatus.broadcast-interval-ms}")
    public void pollAndBroadcast() {
        ServerStatusMessage status = this.statusService.refresh();
        if (status != null) this.serverStatusWebsocket.broadcast(status);
    }
}