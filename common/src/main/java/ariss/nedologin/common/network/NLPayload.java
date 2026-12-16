package ariss.nedologin.common.network;

#if MC_VER >= MC_1_21_1
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record NLPayload<T>(NLPacketRegistry.Packet<T> packet, T value) implements CustomPacketPayload {
    public static <T> CustomPacketPayload.Type<NLPayload<T>> type(NLPacketRegistry.Packet<T> packet) {
        return new CustomPacketPayload.Type<>(packet.id());
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, NLPayload<T>> codec(NLPacketRegistry.Packet<T> packet) {
        return StreamCodec.of(
                (buffer, payload) -> packet.encode(buffer, payload.value()),
                buffer -> new NLPayload<>(packet, packet.decode(buffer))
        );
    }

    @Override
    public CustomPacketPayload.Type<NLPayload<T>> type() {
        return type(packet);
    }
}
#endif
