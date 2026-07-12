package ariss.nedologin.fabric.platform;

import ariss.nedologin.common.network.NLPacketRegistry;
import ariss.nedologin.common.network.NLPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import ariss.nedologin.common.platform.IClientNetworkHelper;

public class FabricClientNetworkHelper implements IClientNetworkHelper {
    @Override
    public void SendMessageLogin(String pwd) {
        send(NLPacketRegistry.MESSAGE_LOGIN, NLPackets.loginPayload(pwd));
    }

    @Override
    public void SendMessageChangePassword(String original, String to) {
        send(NLPacketRegistry.MESSAGE_CHANGE_PASSWORD, NLPackets.changePasswordPayload(original, to));
    }

    private static <T> void send(NLPacketRegistry.Packet<T> packet, T payload) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        packet.encode(buffer, payload);

        ClientPlayNetworking.send(packet.id(), buffer);
    }
}
