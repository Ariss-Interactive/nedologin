package ariss.nedologin.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import ariss.nedologin.common.command.CommandLoader;

public class NedologinFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            if (environment == Commands.CommandSelection.DEDICATED) {
                CommandLoader.commandRegister(dispatcher);
            }
        });
    }
}
