package ariss.nedologin.fabric.network;

#if MC_VER >= MC_1_21_1
import ariss.nedologin.common.network.NLPacketRegistry;
import ariss.nedologin.common.network.NLPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class NetworkLoaderCommon {
    private NetworkLoaderCommon() {}

    public static void registerPayloadTypes() {
        NLPacketRegistry.registerAll(NetworkLoaderCommon::registerType);
    }

    private static <T> void registerType(NLPacketRegistry.Packet<T> packet) {
        if (packet.direction() == NLPacketRegistry.Direction.PLAY_TO_SERVER) {
            PayloadTypeRegistry.playC2S().register(NLPayload.type(packet), NLPayload.codec(packet));
        } else {
            PayloadTypeRegistry.playS2C().register(NLPayload.type(packet), NLPayload.codec(packet));
        }
    }
}
#endif
