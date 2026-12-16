package ariss.nedologin.fabric.network;

import ariss.nedologin.common.network.NLPacketRegistry;
#if MC_VER >= MC_1_21_1
import ariss.nedologin.common.network.NLPayload;
#endif
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class NetworkLoaderServer {
    public static void registerC2SPackets() {
        NLPacketRegistry.registerServerbound(NetworkLoaderServer::registerC2SHandler);
    }

    private static <T> void registerC2SHandler(NLPacketRegistry.Packet<T> packet) {
        #if MC_VER >= MC_1_21_1
        ServerPlayNetworking.registerGlobalReceiver(NLPayload.<T>type(packet), (payload, context) ->
                packet.handleServer(context.player(), payload.value()));
        #else
        ServerPlayNetworking.registerGlobalReceiver(packet.id(), (server, player, handler, buf, responseSender) -> {
            T payload = packet.decode(buf);

            server.execute(() -> packet.handleServer(player, payload));
        });
        #endif
    }
}
