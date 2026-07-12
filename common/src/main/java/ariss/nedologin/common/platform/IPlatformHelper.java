package ariss.nedologin.common.platform;

import net.minecraft.server.MinecraftServer;

import java.nio.file.Path;

public interface IPlatformHelper {
    Path getConfigPath();
    String getVersion();
    MinecraftServer getServer();
}