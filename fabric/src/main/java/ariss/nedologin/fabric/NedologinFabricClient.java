package ariss.nedologin.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import ariss.nedologin.common.client.ClientEvents;
import ariss.nedologin.fabric.network.NetworkLoaderClient;

public class NedologinFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        NetworkLoaderClient.registerS2CPackets();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (handler.getConnection().isMemoryConnection())
                return;

            ClientEvents.onJoinServer();
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> ClientEvents.onClientRegisterCommand(dispatcher));
    }
}
