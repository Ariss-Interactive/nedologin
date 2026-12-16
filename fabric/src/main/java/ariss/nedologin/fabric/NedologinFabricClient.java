package ariss.nedologin.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import ariss.nedologin.common.client.ClientEvents;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.fabric.network.NetworkLoaderClient;
import ariss.nedologin.fabric.platform.FabricClientNetworkHelper;

public class NedologinFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Service.CLIENT_NETWORK = new FabricClientNetworkHelper();

        NetworkLoaderClient.registerS2CPackets();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (handler.getConnection().isMemoryConnection())
                return;

            ClientEvents.onJoinServer();
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> ClientEvents.onClientRegisterCommand(dispatcher));
    }
}
