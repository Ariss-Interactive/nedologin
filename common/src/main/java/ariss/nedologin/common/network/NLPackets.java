package ariss.nedologin.common.network;

import ariss.nedologin.common.NLConfig;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.client.PasswordHolder;
import ariss.nedologin.common.platform.Service;
import ariss.nedologin.common.server.handler.PlayerLoginHandler;
import ariss.nedologin.common.server.storage.NLStorage;
import ariss.nedologin.common.utils.SHA256;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;

public class NLPackets {
    private NLPackets() {}

    public static LoginPayload loginPayload(String password) {
        return new LoginPayload(passwordDigest(password));
    }

    public static void writeLogin(FriendlyByteBuf buffer, LoginPayload payload) {
        buffer.writeUtf(payload.passwordDigest());
    }

    public static LoginPayload readLogin(FriendlyByteBuf buffer) {
        return new LoginPayload(buffer.readUtf());
    }

    public static RequestLoginPayload requestLoginPayload() {
        return RequestLoginPayload.INSTANCE;
    }

    public static void writeRequestLogin(FriendlyByteBuf buffer, RequestLoginPayload payload) {
        // No payload.
    }

    public static RequestLoginPayload readRequestLogin(FriendlyByteBuf buffer) {
        // No payload.
        return requestLoginPayload();
    }

    public static ChangePasswordPayload changePasswordPayload(String originalPassword, String newPassword) {
        return new ChangePasswordPayload(passwordDigest(originalPassword), passwordDigest(newPassword));
    }

    public static void writeChangePassword(FriendlyByteBuf buffer, ChangePasswordPayload payload) {
        buffer.writeUtf(payload.originalPasswordDigest());
        buffer.writeUtf(payload.newPasswordDigest());
    }

    public static ChangePasswordPayload readChangePassword(FriendlyByteBuf buffer) {
        String originalPasswordDigest = buffer.readUtf();
        String newPasswordDigest = buffer.readUtf();

        return new ChangePasswordPayload(originalPasswordDigest, newPasswordDigest);
    }

    public static ChangePasswordResponsePayload changePasswordResponsePayload(boolean success) {
        return new ChangePasswordResponsePayload(success);
    }

    public static void writeChangePasswordResponse(FriendlyByteBuf buffer, ChangePasswordResponsePayload payload) {
        buffer.writeBoolean(payload.success());
    }

    public static ChangePasswordResponsePayload readChangePasswordResponse(FriendlyByteBuf buffer) {
        return changePasswordResponsePayload(buffer.readBoolean());
    }

    public static void handleLogin(ServerPlayer player, LoginPayload payload) {
        handleLogin(player, payload.passwordDigest());
    }

    public static void handleLogin(ServerPlayer player, String passwordDigest) {
        if (!PlayerLoginHandler.initialized()) return;

        PlayerLoginHandler.instance().login(player.getGameProfile().getName(), passwordDigest);
    }

    public static void handleRequestLogin(RequestLoginPayload payload) {
        Service.CLIENT_NETWORK.SendMessageLogin(PasswordHolder.instance().password());
    }

    public static void handleChangePassword(ServerPlayer player, ChangePasswordPayload payload) {
        if (!PlayerLoginHandler.initialized()) {
            player.displayClientMessage(
                    Component.translatable("nedologin.info.password_change_unavailable"),
                    false
            );

            Service.NETWORK.SendMessageChangePasswordResponse(player, false);
            return;
        }

        String username = PlayerLoginHandler.normalizeName(Objects.requireNonNull(player).getGameProfile().getName());

        if (!PlayerLoginHandler.instance().hasPlayerLoggedIn(username)) {
            player.displayClientMessage(
                    Component.translatable("nedologin.info.password_change_fail"),
                    false
            );

            Service.NETWORK.SendMessageChangePasswordResponse(player, false);
            Nedologin.logger.warn("Player {} tried to change password before logging in.", username);
            return;
        }

        if (!NLConfig.INSTANCE.enableChangePassword) {
            player.displayClientMessage(
                    Component.translatable("nedologin.info.password_change_disabled"),
                    false
            );

            Service.NETWORK.SendMessageChangePasswordResponse(player, false);
            return;
        }

        if (NLStorage.instance().storageProvider.checkPassword(username, payload.originalPasswordDigest())) {
            NLStorage.instance().storageProvider.changePassword(username, payload.newPasswordDigest());

            player.displayClientMessage(
                    Component.translatable("nedologin.info.password_change_successful"),
                    false
            );

            Service.NETWORK.SendMessageChangePasswordResponse(player, true);
        } else {
            player.displayClientMessage(
                    Component.translatable("nedologin.info.password_change_fail"),
                    false
            );

            Service.NETWORK.SendMessageChangePasswordResponse(player, false);
            Nedologin.logger.warn("Player {} tried to change password with a wrong password.", username);
        }
    }

    public static void handleChangePasswordResponse(ChangePasswordResponsePayload payload) {
        if (payload.success()) {
            PasswordHolder.instance().applyPending();
        } else {
            PasswordHolder.instance().dropPending();
        }
    }

    private static String passwordDigest(String password) {
        return SHA256.getSHA256(SHA256.getSHA256(password));
    }

    public static final class LoginPayload {
        private final String passwordDigest;

        private LoginPayload(String passwordDigest) {
            this.passwordDigest = passwordDigest;
        }

        public String passwordDigest() {
            return passwordDigest;
        }
    }

    public static final class RequestLoginPayload {
        private static final RequestLoginPayload INSTANCE = new RequestLoginPayload();

        private RequestLoginPayload() {}
    }

    public static final class ChangePasswordPayload {
        private final String originalPasswordDigest;
        private final String newPasswordDigest;

        private ChangePasswordPayload(String originalPasswordDigest, String newPasswordDigest) {
            this.originalPasswordDigest = originalPasswordDigest;
            this.newPasswordDigest = newPasswordDigest;
        }

        public String originalPasswordDigest() {
            return originalPasswordDigest;
        }

        public String newPasswordDigest() {
            return newPasswordDigest;
        }
    }

    public static final class ChangePasswordResponsePayload {
        private final boolean success;

        private ChangePasswordResponsePayload(boolean success) {
            this.success = success;
        }

        public boolean success() {
            return success;
        }
    }
}
