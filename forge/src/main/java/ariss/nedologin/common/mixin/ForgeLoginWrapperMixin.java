package ariss.nedologin.common.mixin;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(targets = "net.minecraftforge.network.LoginWrapper", remap = false)
public abstract class ForgeLoginWrapperMixin {
    @Inject(
            method = "wrapperReceived",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Optional;ifPresent(Ljava/util/function/Consumer;)V",
                    shift = At.Shift.AFTER
            ),
            locals = LocalCapture.CAPTURE_FAILHARD,
            remap = false
    )
    private void nedologin$releaseCopiedLoginPayload(
            NetworkEvent packet,
            CallbackInfo ci,
            NetworkEvent.Context context,
            FriendlyByteBuf wrappedPayload,
            ResourceLocation wrappedChannel,
            FriendlyByteBuf copiedPayload
    ) {
        if (copiedPayload != null && copiedPayload.refCnt() > 0) {
            copiedPayload.release();
        }
    }
}
