package ariss.nedologin.fabric.platform;

import ariss.nedologin.common.network.NLPacketRegistry;
import ariss.nedologin.common.network.NLPackets;
#if MC_VER >= MC_1_21_1
import ariss.nedologin.common.network.NLPayload;
#else
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
#endif
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import ariss.nedologin.common.platform.INetworkHelper;

public class FabricNetworkHelper implements INetworkHelper {
    @Override
    public void SendMessageRequestLogin(ServerPlayer player) {
        send(player, NLPacketRegistry.MESSAGE_REQUEST_LOGIN, NLPackets.requestLoginPayload());
    }

    @Override
    public void SendMessageChangePasswordResponse(ServerPlayer player, boolean status) {
        send(player, NLPacketRegistry.MESSAGE_CHANGE_PASSWORD_RESPONSE, NLPackets.changePasswordResponsePayload(status));
    }

    private static <T> void send(ServerPlayer player, NLPacketRegistry.Packet<T> packet, T payload) {
        #if MC_VER >= MC_1_21_1
        ServerPlayNetworking.send(player, new NLPayload<>(packet, payload));
        #else
        FriendlyByteBuf buffer = PacketByteBufs.create();
        packet.encode(buffer, payload);

        ServerPlayNetworking.send(player, packet.id(), buffer);
        #endif
    }
}
