package ariss.nedologin.fabric.network;

import ariss.nedologin.common.network.NLPacketRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class NetworkLoaderServer {
    public static void registerC2SPackets() {
        NLPacketRegistry.registerServerbound(NetworkLoaderServer::registerC2SHandler);
    }

    private static <T> void registerC2SHandler(NLPacketRegistry.Packet<T> packet) {
        ServerPlayNetworking.registerGlobalReceiver(packet.id(), (server, player, handler, buf, responseSender) -> {
            T payload = packet.decode(buf);

            server.execute(() -> packet.handleServer(player, payload));
        });
    }
}
