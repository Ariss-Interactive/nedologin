package ariss.nedologin.common.client;

import com.mojang.brigadier.CommandDispatcher;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.platform.Service;

public class ClientEvents {
    public static void onJoinServer() {
        Nedologin.logger.debug("Sending login packet to the server...");
        Service.CLIENT_NETWORK.SendMessageLogin(PasswordHolder.instance().password());
    }

    // Regarding the warning: refer to ChangePasswordCommand
    public static void onClientRegisterCommand(CommandDispatcher dispatcher) {
        ChangePasswordCommand.register(dispatcher);
    }
}
