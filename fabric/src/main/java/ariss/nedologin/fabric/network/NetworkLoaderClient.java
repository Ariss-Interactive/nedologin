package ariss.nedologin.fabric.network;

import ariss.nedologin.common.network.NLPacketRegistry;
#if MC_VER >= MC_1_21_1
import ariss.nedologin.common.network.NLPayload;
#endif
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class NetworkLoaderClient {
    public static void registerS2CPackets() {
        NLPacketRegistry.registerClientbound(NetworkLoaderClient::registerS2CHandler);
    }

    private static <T> void registerS2CHandler(NLPacketRegistry.Packet<T> packet) {
        #if MC_VER >= MC_1_21_1
        ClientPlayNetworking.registerGlobalReceiver(NLPayload.<T>type(packet), (payload, context) ->
                packet.handleClient(payload.value()));
        #else
        ClientPlayNetworking.registerGlobalReceiver(packet.id(), (client, handler, buf, responseSender) -> {
            T payload = packet.decode(buf);

            client.execute(() -> packet.handleClient(payload));
        });
        #endif
    }
}
