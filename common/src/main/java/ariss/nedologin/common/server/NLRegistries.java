package ariss.nedologin.common.server;

import ariss.nedologin.common.server.handler.plugins.*;
import ariss.nedologin.common.server.handler.plugins.*;
import ariss.nedologin.common.server.handler.plugins.*;
import net.minecraft.resources.ResourceLocation;
import ariss.nedologin.common.server.handler.HandlerPlugin;
import ariss.nedologin.common.server.storage.StorageProvider;
import ariss.nedologin.common.server.storage.StorageProviderFile;
import ariss.nedologin.common.server.storage.StorageProviderMariaDB;
import ariss.nedologin.common.server.storage.StorageProviderSQLite;
import ariss.nedologin.common.NLConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

public class NLRegistries<S> {
    private final Map<ResourceLocation, Supplier<? extends S>> plugins = new HashMap<>();

    public synchronized void register(ResourceLocation rl, Supplier<? extends S> plugin) {
        if (plugins.containsKey(rl)) {
            throw new IllegalArgumentException("Resource location " + rl.toString() + " already exists.");
        }
        plugins.put(rl, plugin);
    }

    public Optional<Supplier<? extends S>> get(ResourceLocation rl) {
        return Optional.ofNullable(plugins.get(rl));
    }

    public Set<ResourceLocation> list() {
        return plugins.keySet();
    }

    private NLRegistries() {
    }

    public static final NLRegistries<HandlerPlugin> PLUGINS = new NLRegistries<>();
    public static final NLRegistries<StorageProvider> STORAGE_PROVIDERS = new NLRegistries<>();

    static {
        // Default plugins
        PLUGINS.register(NLConstants.id(NLConstants.MODID, "auto_save"), AutoSave::new);
        PLUGINS.register(NLConstants.id(NLConstants.MODID, "protect_coord"), ProtectCoord::new);
        PLUGINS.register(NLConstants.id(NLConstants.MODID, "resend_request"), ResendRequest::new);
        PLUGINS.register(NLConstants.id(NLConstants.MODID, "restrict_game_type"), RestrictGameType::new);
        PLUGINS.register(NLConstants.id(NLConstants.MODID, "restrict_movement"), RestrictMovement::new);
        PLUGINS.register(NLConstants.id(NLConstants.MODID, "timeout"), Timeout::new);

        // Default storage providers
        STORAGE_PROVIDERS.register(NLConstants.id(NLConstants.MODID, "file"),
                () -> mustCall(() -> new StorageProviderFile(NLConstants.NL_ENTRY)));
        STORAGE_PROVIDERS.register(NLConstants.id(NLConstants.MODID, "sqlite"),
                () -> mustCall((Callable<StorageProvider>) StorageProviderSQLite::new));
        STORAGE_PROVIDERS.register(NLConstants.id(NLConstants.MODID, "mariadb"),
                () -> mustCall((Callable<StorageProvider>) StorageProviderMariaDB::new));
    }

    private static <S> S mustCall(Callable<S> callable) {
        try {
            return callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
