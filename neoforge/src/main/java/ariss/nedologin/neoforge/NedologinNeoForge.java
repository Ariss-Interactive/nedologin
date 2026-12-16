package ariss.nedologin.neoforge;

import ariss.nedologin.common.NLConstants;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.client.ClientEvents;
import ariss.nedologin.common.command.CommandLoader;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.common.server.ServerEvents;
import ariss.nedologin.neoforge.network.NetworkLoader;
import ariss.nedologin.neoforge.platform.NeoforgeNetworkHelper;
import ariss.nedologin.neoforge.platform.NeoforgePlatformHelper;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod(NLConstants.MODID)
public final class NedologinNeoForge {
    public NedologinNeoForge(IEventBus modEventBus) {
        Service.PLATFORM = new NeoforgePlatformHelper();
        NeoforgeNetworkHelper network = new NeoforgeNetworkHelper();
        Service.NETWORK = network;
        Service.CLIENT_NETWORK = network;

        modEventBus.addListener(NetworkLoader::register);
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
