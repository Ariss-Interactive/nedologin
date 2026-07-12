package ariss.nedologin.forge.network;

import ariss.nedologin.common.network.NLPacketRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ariss.nedologin.common.NLConstants;

import java.util.Optional;
import java.util.function.Supplier;

public class NetworkLoader {
    private static final ResourceLocation CHANNEL_NAME = new ResourceLocation(NLConstants.MODID, "main");

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            CHANNEL_NAME,
            () -> NLPacketRegistry.PROTOCOL_VERSION,
            NLPacketRegistry.PROTOCOL_VERSION::equals,
            NLPacketRegistry.PROTOCOL_VERSION::equals
    );

    private NetworkLoader() {
        throw new UnsupportedOperationException("No instance");
    }

    public static void registerPackets() {
        NLPacketRegistry.registerAll(NetworkLoader::registerPacket);
    }

    private static int id = 0;

    private static <MSG> void registerPacket(NLPacketRegistry.Packet<MSG> packet) {
        INSTANCE.registerMessage(id++,
                packet.payloadType(),
                (message, buffer) -> packet.encode(buffer, message),
                packet::decode,
                (message, context) -> handlePacket(packet, message, context),
                Optional.of(direction(packet)));
    }

    private static <MSG> void handlePacket(NLPacketRegistry.Packet<MSG> packet, MSG message,
                                           Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();

        try {
            if (packet.direction() == NLPacketRegistry.Direction.PLAY_TO_SERVER) {
                context.enqueueWork(() -> {
                    ServerPlayer player = context.getSender();
                    if (player != null) {
                        packet.handleServer(player, message);
                    }
                });
            } else {
                context.enqueueWork(() -> packet.handleClient(message));
            }
        } finally {
            context.setPacketHandled(true);
        }
    }

    private static NetworkDirection direction(NLPacketRegistry.Packet<?> packet) {
        return packet.direction() == NLPacketRegistry.Direction.PLAY_TO_SERVER
                ? NetworkDirection.PLAY_TO_SERVER
                : NetworkDirection.PLAY_TO_CLIENT;
    }
}
