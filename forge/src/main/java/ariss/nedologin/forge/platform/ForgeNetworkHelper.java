package ariss.nedologin.forge.platform;

import ariss.nedologin.common.network.NLPackets;
import ariss.nedologin.forge.network.NetworkLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import ariss.nedologin.common.platform.IClientNetworkHelper;
import ariss.nedologin.common.platform.INetworkHelper;

public class ForgeNetworkHelper implements INetworkHelper, IClientNetworkHelper {
    @Override
    public void SendMessageRequestLogin(ServerPlayer player) {
        NetworkLoader.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), NLPackets.requestLoginPayload());
    }

    @Override
    public void SendMessageLogin(String pwd) {
        NetworkLoader.INSTANCE.sendToServer(NLPackets.loginPayload(pwd));
    }

    @Override
    public void SendMessageChangePassword(String original, String to) {
        NetworkLoader.INSTANCE.sendToServer(NLPackets.changePasswordPayload(original, to));
    }

    @Override
    public void SendMessageChangePasswordResponse(ServerPlayer player, boolean status) {
        NetworkLoader.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), NLPackets.changePasswordResponsePayload(status));
    }
}
