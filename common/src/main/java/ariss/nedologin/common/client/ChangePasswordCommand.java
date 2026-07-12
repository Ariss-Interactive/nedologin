package ariss.nedologin.common.client;

import ariss.nedologin.common.platform.Service;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.*;

public final class ChangePasswordCommand {
    // I'm using a raw parameterized class because fabric & forge have different dispatchers that quite frankly don't extend/implement the same doohickey
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var theCommand =
                literal("nl")
                        .then(literal("change_password")
                                .then(argument("passwd", StringArgumentType.string())
                                        .executes(ChangePasswordCommand::changePassword)));
        dispatcher.register(theCommand);
    }

    private static int changePassword(CommandContext<CommandSourceStack> context) {
        final var to = StringArgumentType.getString(context, "passwd");

        if (Minecraft.getInstance().hasSingleplayerServer()) {
            feedback("nedologin.info.password_change_singleplayer");
            return 0;
        }

        PasswordHolder.instance().setPendingPassword(to);
        Service.CLIENT_NETWORK.SendMessageChangePassword(PasswordHolder.instance().password(), to);
        return Command.SINGLE_SUCCESS;
    }

    // Loader-agnostic, unlike the context's source
    private static void feedback(String translationKey) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable(translationKey), false);
        }
    }
}
