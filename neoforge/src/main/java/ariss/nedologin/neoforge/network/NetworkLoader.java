package ariss.nedologin.neoforge.network;

import ariss.nedologin.common.network.NLPacketRegistry;
import ariss.nedologin.common.network.NLPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NetworkLoader {
    private NetworkLoader() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(NLPacketRegistry.PROTOCOL_VERSION);

        // NLPacketRegistry.Registrar is a generic method, so a captured lambda won't satisfy it.
        NLPacketRegistry.registerAll(new NLPacketRegistry.Registrar() {
            @Override
            public <T> void register(NLPacketRegistry.Packet<T> packet) {
                if (packet.direction() == NLPacketRegistry.Direction.PLAY_TO_SERVER) {
                    registrar.playToServer(NLPayload.type(packet), NLPayload.codec(packet), (payload, context) ->
                            context.enqueueWork(() -> packet.handleServer((ServerPlayer) context.player(), payload.value())));
                } else {
                    registrar.playToClient(NLPayload.type(packet), NLPayload.codec(packet), (payload, context) ->
                            context.enqueueWork(() -> packet.handleClient(payload.value())));
                }
            }
        });
    }
}
