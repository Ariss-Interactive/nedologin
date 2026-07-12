package ariss.nedologin.fabric.network;

import ariss.nedologin.common.network.NLPacketRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class NetworkLoaderClient {
    public static void registerS2CPackets() {
        NLPacketRegistry.registerClientbound(NetworkLoaderClient::registerS2CHandler);
    }

    private static <T> void registerS2CHandler(NLPacketRegistry.Packet<T> packet) {
        ClientPlayNetworking.registerGlobalReceiver(packet.id(), (client, handler, buf, responseSender) -> {
            T payload = packet.decode(buf);

            client.execute(() -> packet.handleClient(payload));
        });
    }
}
