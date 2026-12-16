package ariss.nedologin.common.mixin;

import ariss.nedologin.common.server.handler.PlayerLoginHandler;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.NLConfig;
import ariss.nedologin.common.server.ServerEvents;
import ariss.nedologin.common.server.storage.NLStorage;

import java.net.SocketAddress;

@Mixin(PlayerList.class)
public class MixinPlayerManager {

    @Unique
    private final PlayerList nedologin$playerList = (PlayerList) (Object) this;

    @Inject(method = "canPlayerLogin", at = @At("HEAD"), cancellable = true)
    private void canPlayerLogin(SocketAddress pSocketAddress, GameProfile pGameProfile, CallbackInfoReturnable<Component> cir) {
        ServerPlayer onlinePlayer = nedologin$playerList.getPlayerByName(pGameProfile.getName());

        if (onlinePlayer != null && PlayerLoginHandler.instance().hasPlayerLoggedIn(onlinePlayer.getGameProfile().getName())) {
            cir.setReturnValue(Component.literal("Someone is already playing with that nickname."));
            Nedologin.logger.warn("Someone tried to log in as an already present player {}", pGameProfile.getName());
        }

        if (!NLStorage.instance().storageProvider.registered(pGameProfile.getName()) && !NLConfig.INSTANCE.autoRegister) {
            // this sounds like that one ""
            Nedologin.logger.warn("Player {} tried to register (automatic registration is disabled)", pGameProfile.getName());
            cir.setReturnValue(Component.literal("Automatic registration is disabled on this server."));
        }
    }

    @Inject(method = "placeNewPlayer", at = @At("RETURN"))
    #if MC_VER >= MC_1_21_1
    private void onPlayerConnect(Connection connection, ServerPlayer serverPlayer, net.minecraft.server.network.CommonListenerCookie cookie, CallbackInfo ci) {
    #else
    private void onPlayerConnect(Connection connection, ServerPlayer serverPlayer, CallbackInfo ci) {
    #endif
        if (connection.isMemoryConnection())
            return;

        ServerEvents.playerJoin(serverPlayer);
    }
}
