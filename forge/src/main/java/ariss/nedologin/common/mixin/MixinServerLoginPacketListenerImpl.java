package ariss.nedologin.common.mixin;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.login.ServerboundCustomQueryPacket;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * This and the other class is necessary to fix forge's memory leaks.
 * All because Lex is a moron
 * @see ForgeLoginWrapperMixin
 */
@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class MixinServerLoginPacketListenerImpl {
    @Inject(method = "handleCustomQueryPacket", at = @At("TAIL"))
    private void nedologin$releaseWrappedLoginPayload(ServerboundCustomQueryPacket packet, CallbackInfo ci) {
        FriendlyByteBuf data = packet.getData();
        if (data != null && data.refCnt() > 0) {
            data.release();
        }
    }
}
