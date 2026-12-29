import type {RCONRequest} from "../types/minecraft";
import axiosInstance from "../axiosInstance.ts";

interface UseMinecraftExports {
    startMCServer(): Promise<void>;
    stopMCServer(): Promise<void>;
    restartMCServer(): Promise<void>;
    doRCON(request: RCONRequest): Promise<void>;
}

export default function useMinecraft(): UseMinecraftExports {

    async function startMCServer(): Promise<void> {
        await axiosInstance.post("/minecraft/server/start");
    }

    async function stopMCServer(): Promise<void> {
        await axiosInstance.post("/minecraft/server/stop");
    }

    async function restartMCServer(): Promise<void> {
        await axiosInstance.post("/minecraft/server/restart");
    }

    async function doRCON(request: RCONRequest): Promise<void> {
        await axiosInstance.post("/minecraft/RCON", request);
    }

    return {startMCServer, stopMCServer, restartMCServer, doRCON}
}