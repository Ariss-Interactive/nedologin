package ariss.nedologin.common.server.handler;

import com.google.common.collect.ImmutableSet;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import ariss.nedologin.common.Nedologin;
import ariss.nedologin.common.server.storage.NLStorage;
import ariss.nedologin.common.server.NLRegistries;
import ariss.nedologin.common.platform.Service;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

public final class PlayerLoginHandler {
    private static PlayerLoginHandler INSTANCE;

    private final Set<Login> loginList = ConcurrentHashMap.newKeySet();
    private final ScheduledExecutorService executor = new ScheduledThreadPoolExecutor(2, new ThreadFactoryBuilder()
            .setNameFormat("Nedologin-Worker-%d")
            .build());
    private final Map<ResourceLocation, HandlerPlugin> plugins = new ConcurrentHashMap<>();

    private PlayerLoginHandler(Stream<ResourceLocation> plugins) {
        // Load plugins
        plugins.forEach(this::loadPlugin);
    }

    public void loadPlugin(ResourceLocation rl) {
        if (this.plugins.containsKey(rl)) return;
        Nedologin.logger.info("Loading plugin {}", rl.toString());
        HandlerPlugin plugin = NLRegistries.PLUGINS.get(rl).orElseThrow(() -> new IllegalArgumentException("No such plugin found: " + rl)).get();

        // Should not be possible though
        Optional.ofNullable(this.plugins.put(rl, plugin)).ifPresent(HandlerPlugin::disable);
        plugin.enable(executor);
    }

    public void unloadPlugin(ResourceLocation rl) {
        Optional.ofNullable(plugins.remove(rl)).ifPresent(p -> {
            p.disable();
            Nedologin.logger.info("Unloaded plugin {}", rl.toString());
        });
    }

    public Collection<ResourceLocation> listPlugins() {
        return new ImmutableSet.Builder<ResourceLocation>().addAll(this.plugins.keySet()).build();
    }

    public static void initLoginHandler(Stream<ResourceLocation> pluginList) {
        if (INSTANCE != null) throw new IllegalStateException();
        INSTANCE = new PlayerLoginHandler(pluginList);
    }

    // Singleton
    public static PlayerLoginHandler instance() {
        if (INSTANCE == null) throw new IllegalStateException();
        return INSTANCE;
    }

    public static boolean initialized() {
        return INSTANCE != null;
    }

    public static boolean isAwaitingLogin(String name) {
        return initialized() && !INSTANCE.hasPlayerLoggedIn(name);
    }

    public void login(String id, String pwd) {
        id = normalizeName(id);
        MinecraftServer server = Service.PLATFORM.getServer();
        Login login = getLoginByName(id);
        ServerPlayer player = server.getPlayerList().getPlayerByName(id);

        // Though player shouldn't be null if login is not null
        if (login == null || player == null) {
            return;
        }

        String ip = player.getIpAddress();
        if (!NLStorage.instance().storageProvider.registered(id)) {
            NLStorage.instance().storageProvider.register(id, pwd);
            Nedologin.logger.info("Player {} ({}) has successfully registered.", id, ip);
            finishLogin(id, player, login);
        } else if (NLStorage.instance().storageProvider.checkPassword(id, pwd)) {
            Nedologin.logger.info("Player {} ({}) has successfully logged in.", id, ip);
            finishLogin(id, player, login);
        } else {
            Nedologin.logger.warn("Player {} ({}) tried to login with a wrong password.", id, ip);
            player.connection.disconnect(Component.literal("Wrong Password."));
        }
    }

    public void playerJoin(final ServerPlayer player) {
        Login login = new Login(player);
        loginList.add(login);
        plugins.values().forEach(p -> p.preLogin(player, login));
    }

    public void playerLeave(final ServerPlayer player) {
        removeLoginsByName(player.getGameProfile().getName());
        plugins.values().forEach(p -> p.preLogout(player));
    }

    public void postLogin(final ServerPlayer player, final Login login) {
        plugins.values().forEach(p -> p.postLogin(player, login));
    }

    public boolean hasPlayerLoggedIn(String id) {
        String name = normalizeName(id);
        return loginList.stream().noneMatch(e -> e.name.equals(name));
    }

    public void stop() {
        Nedologin.logger.info("Shutting down player login handler");
        Nedologin.logger.info("Disabling all plugins");
        this.plugins.values().forEach(HandlerPlugin::disable);
        this.plugins.clear();
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                Nedologin.logger.error("Timed out waiting player login handler to terminate.");
            }
        } catch (InterruptedException ignore) {
            Nedologin.logger.error("Interrupted when waiting player login handler to terminate.");
        }
    }

    @Nullable
    private Login getLoginByName(String name) {
        String normalizedName = normalizeName(name);
        return loginList.stream().filter(l -> l.name.equals(normalizedName)).findAny().orElse(null);
    }

    private void finishLogin(String name, ServerPlayer player, Login login) {
        removeLoginsByName(name);
        postLogin(player, login);
    }

    private void removeLoginsByName(String name) {
        String normalizedName = normalizeName(name);
        loginList.removeIf(l -> l.name.equals(normalizedName));
    }

    public static String normalizeName(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
