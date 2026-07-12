package ariss.nedologin.common.server.handler.plugins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import ariss.nedologin.common.server.LastPosData;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.common.server.handler.HandlerPlugin;
import ariss.nedologin.common.server.handler.Login;
import ariss.nedologin.common.server.handler.PlayerLoginHandler;
import ariss.nedologin.common.server.storage.Position;

public final class ProtectCoord implements HandlerPlugin {
    @Override
    public void preLogin(ServerPlayer player, Login login) {
        // NO-OP
    }

    @Override
    public void postLogin(ServerPlayer player, Login login) {
        Service.PLATFORM.getServer().tell(new TickTask(1, () -> {
            Position lastPos = LastPosData.getLastPos(player);

            if (lastPos.equals(LastPosData.defaultPosition)) {
                player.setPos(login.posX, login.posY, login.posZ);
            } else {
                player.setPos(lastPos.x(), lastPos.y(), lastPos.z());
                player.connection.teleport(lastPos.x(), lastPos.y(), lastPos.z(), login.rotY, login.rotX);
            }
        }));
    }

    @Override
    public void preLogout(ServerPlayer player) {
        try {
            if (PlayerLoginHandler.instance().hasPlayerLoggedIn(player.getGameProfile().getName())) {
                final Position pos = new Position(player.getX(), player.getY(), player.getZ());
                LastPosData.setLastPos(player, pos);
            }
            BlockPos spawnPoint = player.serverLevel().getSharedSpawnPos();
            player.setPos(spawnPoint.getX(), spawnPoint.getY(), spawnPoint.getZ());
        } catch (Exception ex) {
            Nedologin.logger.error("Fail to set player position to spawn point when logging out.", ex);
        }
    }

    @Override
    public void disable() {
        // NO-OP
    }
}
