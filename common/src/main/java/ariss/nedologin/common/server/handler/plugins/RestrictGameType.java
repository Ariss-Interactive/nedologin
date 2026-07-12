package ariss.nedologin.common.server.handler.plugins;

import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.common.server.handler.HandlerPlugin;
import ariss.nedologin.common.server.handler.Login;
import ariss.nedologin.common.server.storage.NLStorage;

public final class RestrictGameType implements HandlerPlugin {
    @Override
    public void preLogin(ServerPlayer player, Login login) {
        Service.PLATFORM.getServer().tell(new TickTask(1, () -> player.setGameMode(GameType.SPECTATOR)));
    }

    @Override
    public void postLogin(ServerPlayer player, Login login) {
        Service.PLATFORM.getServer().tell(new TickTask(1, () -> player.setGameMode(NLStorage.instance().storageProvider.gameType(login.name))));
    }

    @Override
    public void preLogout(ServerPlayer player) {
        player.setGameMode(GameType.SPECTATOR);
    }

    @Override
    public void disable() {
        // NO-OP
    }
}
