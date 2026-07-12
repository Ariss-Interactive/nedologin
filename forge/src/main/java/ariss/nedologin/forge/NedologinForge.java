package ariss.nedologin.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraft.commands.Commands;
import ariss.nedologin.common.NLConstants;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.client.ClientEvents;
import ariss.nedologin.common.command.CommandLoader;
import ariss.nedologin.forge.network.NetworkLoader;
import ariss.nedologin.common.server.ServerEvents;

@Mod(NLConstants.MODID)
public class NedologinForge {
    public NedologinForge() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLCommonSetupEvent e) -> NetworkLoader.registerPackets());
    }

    @Mod.EventBusSubscriber(modid = NLConstants.MODID, value = Dist.DEDICATED_SERVER)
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
    }

    @Mod.EventBusSubscriber(modid = NLConstants.MODID)
    public static class NedologinCommonEvents {
        @SubscribeEvent
        public static void commandRegister(RegisterCommandsEvent event) {
            if (event.getCommandSelection() == Commands.CommandSelection.DEDICATED) {
                CommandLoader.commandRegister(event.getDispatcher());
            }
        }
    }

    @Mod.EventBusSubscriber(modid = NLConstants.MODID, value = Dist.CLIENT)
    public static class NedologinClientEvents {
        @SubscribeEvent
        public static void joinServer(ClientPlayerNetworkEvent.LoggingIn event) {
            if (event.getConnection().isMemoryConnection())
                return;

            ClientEvents.onJoinServer();
        }

        @SubscribeEvent
        public static void onClientRegisterCommand(RegisterClientCommandsEvent event) {
            ClientEvents.onClientRegisterCommand(event.getDispatcher());
        }
    }
}
