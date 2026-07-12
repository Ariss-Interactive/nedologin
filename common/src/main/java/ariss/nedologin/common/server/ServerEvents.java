package ariss.nedologin.common.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.common.server.handler.PlayerLoginHandler;

public class ServerEvents {
    public static void playerJoin(Player player) {
        PlayerLoginHandler.instance().playerJoin((ServerPlayer)player);

        Service.NETWORK.SendMessageRequestLogin((ServerPlayer)player);
    }

    public static void playerLeave(Player player) {
        PlayerLoginHandler.instance().playerLeave((ServerPlayer)player);
    }
}
