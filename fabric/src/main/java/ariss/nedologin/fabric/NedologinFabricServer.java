package ariss.nedologin.fabric;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.fabric.network.NetworkLoaderServer;
import ariss.nedologin.fabric.platform.FabricPlatformHelper;
import ariss.nedologin.common.server.ServerEvents;

public class NedologinFabricServer implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        NetworkLoaderServer.registerC2SPackets();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            FabricPlatformHelper.minecraftServer = server;
            Nedologin.ServerInit(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Nedologin.ServerStop());
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ServerEvents.playerLeave(handler.player));
    }
}
