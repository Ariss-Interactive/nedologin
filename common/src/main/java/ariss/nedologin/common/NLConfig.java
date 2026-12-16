package ariss.nedologin.common;

import ariss.nedologin.common.platform.Service;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlWriter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class NLConfig {
    public static NLConfig INSTANCE;
    public final int secs;
    public final List<String> whitelistCommands;
    public final boolean autoRegister;
    public final String storageProvider;
    public final boolean enableChangePassword;
    public final List<String> plugins;
    public final int defaultGameType;
    public final Config rawConfig;

    public NLConfig(int secs, List<String> whitelistCommands, boolean autoRegister, String storageProvider,
                    boolean enableChangePassword, List<String> plugins, int defaultGameType, Config rawConfig) {
        this.secs = secs;
        this.whitelistCommands = whitelistCommands;
        this.autoRegister = autoRegister;
        this.storageProvider = storageProvider;
        this.enableChangePassword = enableChangePassword;
        this.plugins = plugins;
        this.defaultGameType = defaultGameType;
        this.rawConfig = rawConfig;
    }


    public static void fetchConfig() throws IOException {
        Path path = Service.PLATFORM.getConfigPath().resolve("nedologin.toml");
        Files.createDirectories(path.getParent());
        try (CommentedFileConfig config = CommentedFileConfig.builder(path, TomlFormat.instance())
                .sync()
                .preserveInsertionOrder()
                .build()) {

            config.load();

            if (mkDefaultOptions(config)) {
                TomlWriter writer = new TomlWriter();
                writer.setIndentArrayElementsPredicate(objects -> true);

                try (BufferedWriter out = Files.newBufferedWriter(path)) {
                    writer.write(config, out);
                }
            }

            INSTANCE = readConfig(config);
        }
    }

    private static boolean mkDefaultOptions(CommentedFileConfig config) {
        boolean shouldSave = false;

        if (!config.contains("login.timeout_seconds")) {
            config.set("login.timeout_seconds", 5);
            config.setComment("login.timeout_seconds", " How many seconds to wait before kicking an unauthenticated user out\n Default: 5");
            shouldSave = true;
        }

        if (!config.contains("login.auto_register")) {
            config.set("login.auto_register", true);
            config.setComment("login.auto_register", " Whether to register the user on first login.\n Disabling this means you will have to manually register players.\n Default: true");
            shouldSave = true;
        }

        if (!config.contains("login.whitelist_commands")) {
            config.set("login.whitelist_commands", Collections.emptyList());
            config.setComment("login.whitelist_commands", " The commands that the player can execute while not logged in.\n Default: []");
            shouldSave = true;
        }

        if (!config.contains("server.storage_provider")) {
            config.set("server.storage_provider", "nedologin:file");
            config.setComment("server.storage_provider", " The storage provider to be used for storing passwords.\n Default: \"nedologin:file\"");
            shouldSave = true;
        }

        if (!config.contains("server.plugins")) {
            config.set("server.plugins", Arrays.asList(
                    "nedologin:auto_save",
                    "nedologin:resend_request",
                    "nedologin:restrict_game_type",
                    "nedologin:restrict_movement",
                    "nedologin:timeout"
            ));
            config.setComment("server.plugins", " The plugins to be loaded at startup.\n Default: [\n  \"nedologin:auto_save\",\n  \"nedologin:resend_request\",\n  \"nedologin:restrict_game_type\",\n  \"nedologin:restrict_movement\",\n  \"nedologin:timeout\"\n ]");
            shouldSave = true;
        }

        if (!config.contains("server.default_game_type")) {
            config.set("server.default_game_type", 0);
            config.setComment("server.default_game_type", " The default game type to be set at login, expressed as an integer.\n Default: 0");
            shouldSave = true;
        }

        if (!config.contains("server.enable_change_password")) {
            config.set("server.enable_change_password", true);
            config.setComment("server.enable_change_password", " Allows the player to change the password, in-game.\n Disabling this means you need to implement your own means of changing passwords.\n Default: true");
            shouldSave = true;
        }

        return shouldSave;
    }

    private static NLConfig readConfig(CommentedFileConfig config) {
        return new NLConfig(
                config.getInt("login.timeout_seconds"),
                config.get("login.whitelist_commands"),
                config.get("login.auto_register"),
                config.get("server.storage_provider"),
                config.get("server.enable_change_password"),
                config.get("server.plugins"),
                config.get("server.default_game_type"),
                config);
    }
}
