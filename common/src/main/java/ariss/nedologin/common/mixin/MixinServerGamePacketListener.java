package ariss.nedologin.common.mixin;

import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ariss.nedologin.common.server.handler.PlayerLoginHandler;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListener {
    @Shadow public ServerPlayer player;

    @Unique
    private boolean awaitingLogin() {
        return PlayerLoginHandler.isAwaitingLogin(player.getGameProfile().getName());
    }

    @Inject(method = "handleChat", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockChat(ServerboundChatPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }

    @Inject(method = "handleInteract", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockInteract(ServerboundInteractPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }

    @Inject(method = "handleUseItemOn", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockUseItemOn(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }

    @Inject(method = "handleUseItem", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockUseItem(ServerboundUseItemPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }

    @Inject(method = "handlePlayerAction", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockPlayerAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }

    @Inject(method = "handleContainerClick", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockContainerClick(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
    private void nedologin$blockCreativeSlot(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        if (awaitingLogin()) ci.cancel();
    }
}
