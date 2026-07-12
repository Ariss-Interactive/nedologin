package ariss.nedologin.common.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import ariss.nedologin.common.server.NLRegistries;
import ariss.nedologin.common.server.handler.PlayerLoginHandler;
import ariss.nedologin.common.server.storage.NLStorage;
import ariss.nedologin.common.platform.Service;

import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;


public class NLCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("nedologin")
                .then(Commands.literal("save").requires((c) -> c.hasPermission(3))
                        .executes(NLCommand::save))
                .then(Commands.literal("unregister").requires((c) -> c.hasPermission(3))
                        .then(Commands.argument("entry", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(NLStorage.instance().storageProvider.getAllRegisteredUsername(), builder))
                                .executes(NLCommand::unregister)))
                .then(Commands.literal("setDefaultGameType").requires((c) -> c.hasPermission(3))
                        .then(Commands.argument("entry", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(NLStorage.instance().storageProvider.getAllRegisteredUsername(), builder))
                                .then(Commands.argument("mode", IntegerArgumentType.integer(0, 3))
                                        .executes(NLCommand::setDefaultGamemode))))
                .then(Commands.literal("plugin").requires((c) -> c.hasPermission(3))
                        .then(Commands.literal("load")
                                .then(Commands.argument("plugin", StringArgumentType.greedyString())
                                        .suggests((ctx, builder) -> {
                                            Set<ResourceLocation> plugins = new HashSet<>(NLRegistries.PLUGINS.list());
                                            plugins.removeAll(PlayerLoginHandler.instance().listPlugins());
                                            return SharedSuggestionProvider.suggest(plugins.stream().map(ResourceLocation::toString), builder);
                                        })
                                        .executes(NLCommand::loadPlugin)))
                        .then(Commands.literal("unload")
                                .then(Commands.argument("plugin", StringArgumentType.greedyString())
                                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                                PlayerLoginHandler.instance().listPlugins().stream().map(ResourceLocation::toString),
                                                builder
                                        ))
                                        .executes(NLCommand::unloadPlugin)))
                        .then(Commands.literal("list")
                                .executes(NLCommand::listAvailablePlugins))
                        .then(Commands.literal("loaded")
                                .executes(NLCommand::listLoadedPlugins)))
                .then(Commands.literal("about").executes(NLCommand::about));

        dispatcher.register(command);
    }


    private static int save(CommandContext<CommandSourceStack> ctx) {
        try {
            long start = System.currentTimeMillis();
            NLStorage.instance().storageProvider.save();
            long cost = System.currentTimeMillis() - start;
            ctx.getSource().sendSuccess(() -> Component.literal("Done. Took " + cost + " ms."), true);
        } catch (IOException e) {
            ctx.getSource().sendSuccess(() -> Component.literal("Error during saving entries, see log for details"), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int unregister(CommandContext<CommandSourceStack> ctx) {
        NLStorage.instance().storageProvider.unregister(StringArgumentType.getString(ctx, "entry"));
        ctx.getSource().sendSuccess(() -> Component.literal("Successfully unregistered."), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int setDefaultGamemode(CommandContext<CommandSourceStack> ctx) {
        GameType gameType = GameType.byId(ctx.getArgument("mode", Integer.class));
        NLStorage.instance().storageProvider.setGameType(StringArgumentType.getString(ctx, "entry"), gameType);
        ctx.getSource().sendSuccess(() -> Component.literal("Successfully set entry default game type to " + gameType.getName() + "."), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int about(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(
                () -> Component.translatable("nedologin.command.about.info", Service.PLATFORM.getVersion()),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int loadPlugin(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ResourceLocation plugin = ResourceLocation.read(new StringReader(StringArgumentType.getString(ctx, "plugin")));
        if (NLRegistries.PLUGINS.get(plugin).isEmpty()) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("nedologin.command.plugin.not_found", plugin.toString()),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }
        if (PlayerLoginHandler.instance().listPlugins().contains(plugin)) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("nedologin.command.plugin.already_loaded", plugin.toString()),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        PlayerLoginHandler.instance().loadPlugin(plugin);

        ctx.getSource().sendSuccess(
                () -> Component.translatable("nedologin.command.plugin.load_success", plugin.toString()),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int unloadPlugin(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ResourceLocation plugin = ResourceLocation.read(new StringReader(StringArgumentType.getString(ctx, "plugin")));
        if (NLRegistries.PLUGINS.get(plugin).isEmpty()) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("nedologin.command.plugin.not_found", plugin.toString()),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }
        if (!PlayerLoginHandler.instance().listPlugins().contains(plugin)) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("nedologin.command.plugin.not_loaded", plugin.toString()),
                    true
            );
            return Command.SINGLE_SUCCESS;
        }

        PlayerLoginHandler.instance().unloadPlugin(plugin);
        ctx.getSource().sendSuccess(
                () -> Component.translatable("nedologin.command.plugin.unload_success", plugin.toString()),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int listAvailablePlugins(CommandContext<CommandSourceStack> ctx) {
        Collection<ResourceLocation> plugins = NLRegistries.PLUGINS.list();
        ctx.getSource().sendSuccess(
                () -> Component.translatable("nedologin.command.plugin.available_plugin_header"),
                false
        );
        for (ResourceLocation plugin : plugins) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("nedologin.command.plugin.list_member", plugin.toString()),
                    false
            );
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int listLoadedPlugins(CommandContext<CommandSourceStack> ctx) {
        Collection<ResourceLocation> plugins = PlayerLoginHandler.instance().listPlugins();
        ctx.getSource().sendSuccess(
                () -> Component.translatable("nedologin.command.plugin.loaded_plugin_header"),
                false
        );
        for (ResourceLocation plugin : plugins) {
            ctx.getSource().sendSuccess(
                    () -> Component.translatable("nedologin.command.plugin.list_member", plugin.toString()),
                    false
            );
        }
        return Command.SINGLE_SUCCESS;
    }

}
