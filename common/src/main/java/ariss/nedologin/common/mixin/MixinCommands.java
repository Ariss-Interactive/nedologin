package ariss.nedologin.common.mixin;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ariss.nedologin.common.NLConfig;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.server.handler.PlayerLoginHandler;

@SuppressWarnings("CancellableInjectionUsage") // IDE plugin bug ig, it gets cancelled on line 41
@Mixin(Commands.class)
public class MixinCommands {
    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    #if MC_VER >= MC_1_21_1
    private void canUseCommand(ParseResults<CommandSourceStack> parseResults, String string, CallbackInfo ci) {
    #else
    private void canUseCommand(ParseResults<CommandSourceStack> parseResults, String string, CallbackInfoReturnable<Integer> cir) {
    #endif
        Nedologin.logger.debug("Checking command '{}'", string);

        CommandSourceStack realSource = parseResults.getContext().getSource();

        if (!realSource.isPlayer())
            return;

        if (PlayerLoginHandler.instance().hasPlayerLoggedIn(realSource.getPlayer().getGameProfile().getName()))
            return;


        if (NLConfig.INSTANCE.whitelistCommands.contains(string))
            return;

        Nedologin.logger.warn("Denied {} to execute command '{}' before login", string, string);

        #if MC_VER >= MC_1_21_1
        ci.cancel();
        #else
        cir.cancel();
        #endif
    }
}