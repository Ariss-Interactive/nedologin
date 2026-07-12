package ariss.nedologin;

import ariss.nedologin.client.PasswordHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import ariss.nedologin.command.CommandLoader;
import ariss.nedologin.server.ServerLoader;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@Mod(NLConstants.MODID)
@ParametersAreNonnullByDefault
public final class NedologinNeoForge {
    public NedologinNeoForge(ModContainer container) {
        container.getEventBus().addListener(ServerLoader::serverSetup);
        // container.getEventBus().addListener((FMLCommonSetupEvent e) -> NetworkLoader.registerPackets());

        container.registerConfig(ModConfig.Type.SERVER, NLConfig.SERVER_SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, NLConfig.CLIENT_SPEC);
    }

    @EventBusSubscriber(modid = NLConstants.MODID, value = Dist.DEDICATED_SERVER)
    public static class NedologinServerEvents {
        @SubscribeEvent
        public static void serverStopped(ServerStoppedEvent e) {
            Nedologin.ServerStop();
        }

        @SubscribeEvent
        public static void serverStarted(ServerStartingEvent e) {
            Nedologin.ServerInit(e.getServer());
        }

        @SubscribeEvent
        public static void playerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
            ServerEvents.playerLeave(event.getEntity());
        }

        @SubscribeEvent
        public static void playerJoin(PlayerEvent.PlayerLoggedInEvent event) {
            // ServerEvents.playerJoin(event.getEntity());
        }
    }

    @EventBusSubscriber(modid = NLConstants.MODID)
    public static class NedologinCommonEvents {
        @SubscribeEvent
        public static void commandRegister(RegisterCommandsEvent event) {
            if (event.getCommandSelection() == Commands.CommandSelection.DEDICATED) {
                CommandLoader.commandRegister(event.getDispatcher());
            }
        }
    }

    @EventBusSubscriber(modid = NLConstants.MODID, value = Dist.CLIENT)
    public static class NedologinClientEvents {
        @SubscribeEvent
        public static void joinServer(ClientPlayerNetworkEvent.LoggingIn event) {
            NLConstants.logger.info("Sending login packet to the server...");
            Service.CLIENT_NETWORK.SendMessageLogin(PasswordHolder.instance().password());
        }

        @SubscribeEvent
        public static void onClientRegisterCommand(RegisterClientCommandsEvent event) {
            ClientEvents.onClientRegisterCommand(event.getDispatcher());
        }

        @SubscribeEvent
        public static void onGuiInit(ScreenEvent.Init.Post event) {
            ClientHooks.ClientEvents.onGuiInit(event.getScreen());
        }
    }
}
