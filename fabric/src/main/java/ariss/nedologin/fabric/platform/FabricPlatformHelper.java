package ariss.nedologin.fabric.platform;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import ariss.nedologin.common.NLConstants;
import ariss.nedologin.common.platform.IPlatformHelper;
import java.nio.file.Path;

public class FabricPlatformHelper implements IPlatformHelper {
    public static MinecraftServer minecraftServer;

    @Override
    public String getVersion() {
        return FabricLoader.getInstance().getModContainer(NLConstants.MODID).get().getMetadata().getVersion().getFriendlyString();
    }

    @Override
    public MinecraftServer getServer() {
        return minecraftServer;
    }

    @Override
    public Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
