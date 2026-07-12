package ariss.nedologin.common.mixin;

import ariss.nedologin.common.client.SetPasswordScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component component) {
        super(component);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addPasswordButton(CallbackInfo ci) {
        children().stream()
                .filter(w -> w instanceof AbstractWidget)
                .map(w -> (AbstractWidget) w)
                .filter(w -> w.getMessage()
                        .getString()
                        .equals(I18n.get("menu.multiplayer")))
                .findFirst()
                .ifPresent(w -> addRenderableWidget(createButton(w)));
    }

    @Unique
    private Button createButton(AbstractWidget w) {
        #if MC_VER >= MC_1_20_1
        return Button.builder(Component.literal("P"),
                        btn -> Minecraft.getInstance().setScreen(new SetPasswordScreen(this)))
                .bounds(w.getX() + w.getWidth() + 5, w.getY(), 20, 20).build();
        #endif
    }
}
