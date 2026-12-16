package ariss.nedologin.neoforge.platform;

import ariss.nedologin.common.network.NLPacketRegistry;
import ariss.nedologin.common.network.NLPackets;
import ariss.nedologin.common.network.NLPayload;
import ariss.nedologin.common.platform.IClientNetworkHelper;
import ariss.nedologin.common.platform.INetworkHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoforgeNetworkHelper implements INetworkHelper, IClientNetworkHelper {
    @Override
    public void SendMessageRequestLogin(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new NLPayload<>(NLPacketRegistry.MESSAGE_REQUEST_LOGIN, NLPackets.requestLoginPayload()));
    }

    @Override
    public void SendMessageLogin(String pwd) {
        PacketDistributor.sendToServer(new NLPayload<>(NLPacketRegistry.MESSAGE_LOGIN, NLPackets.loginPayload(pwd)));
    }

    @Override
    public void SendMessageChangePassword(String original, String to) {
        PacketDistributor.sendToServer(new NLPayload<>(NLPacketRegistry.MESSAGE_CHANGE_PASSWORD, NLPackets.changePasswordPayload(original, to)));
    }

    @Override
    public void SendMessageChangePasswordResponse(ServerPlayer player, boolean status) {
        PacketDistributor.sendToPlayer(player, new NLPayload<>(NLPacketRegistry.MESSAGE_CHANGE_PASSWORD_RESPONSE, NLPackets.changePasswordResponsePayload(status)));
    }
}
