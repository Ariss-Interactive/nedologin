package ariss.nedologin.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import ariss.nedologin.common.command.CommandLoader;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.fabric.platform.FabricNetworkHelper;
import ariss.nedologin.fabric.platform.FabricPlatformHelper;

public class NedologinFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Service.PLATFORM = new FabricPlatformHelper();
        Service.NETWORK = new FabricNetworkHelper();

        #if MC_VER >= MC_1_21_1
        ariss.nedologin.fabric.network.NetworkLoaderCommon.registerPayloadTypes();
        #endif

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            if (environment == Commands.CommandSelection.DEDICATED) {
                CommandLoader.commandRegister(dispatcher);
            }
        });
    }
}
