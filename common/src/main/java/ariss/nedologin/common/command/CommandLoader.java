package ariss.nedologin.common.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

public final class CommandLoader {
    public static void commandRegister(CommandDispatcher<CommandSourceStack> event) {
        NLCommand.register(event);
    }
}
