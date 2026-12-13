package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.RegistryParser;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;


public class InfoGameModelCommand<C extends CommandSourceStack, T extends Identifiable> implements CloudCommand<C> {

    private static final CommandFlag<Void> SIMPLE_FLAG = CommandFlag.builder("simple")
            .withAliases("s")
            .build();

    private final String name;
    private final String permission;

    private final MessageContainer messageContainer;
    private final CommandUtil.MessageProvider<T> simpleMessageProvider;
    private final CommandUtil.MessageProvider<T> detailedMessageProvider;

    private final CloudKey<T> modelKey;
    private final ParserDescriptor<C, T> registryParser;

    public InfoGameModelCommand(
            @NotNull Class<T> modelClass,
            @NotNull String name,
            @NotNull String permission,
            @NotNull GameModelRegistry<T> registry,
            @NotNull MessageContainer messageContainer,
            @NotNull CommandUtil.MessageProvider<T> simpleMessageProvider,
            @NotNull CommandUtil.MessageProvider<T> detailedMessageProvider) {
        this.name = name;
        this.permission = permission;
        this.messageContainer = messageContainer;
        this.simpleMessageProvider = simpleMessageProvider;
        this.detailedMessageProvider = detailedMessageProvider;
        this.modelKey = CloudKey.of(name, modelClass);
        this.registryParser = RegistryParser.registryParser(modelClass, registry);
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("info")
                .literal(this.name)
                .permission(this.permission)
                .required(this.modelKey, this.registryParser)
                .flag(SIMPLE_FLAG)
                .handler(this::handle);
    }

    private @NotNull CommandUtil.MessageProvider<T> getProvider(boolean simpleMode) {
        return simpleMode ? this.simpleMessageProvider : this.detailedMessageProvider;
    }

    private void handle(@NotNull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        T element = context.get(this.modelKey);
        boolean simpleMode = context.flags().isPresent(SIMPLE_FLAG);
        Component message = getProvider(simpleMode).buildMessage(this.messageContainer, element);
        sender.sendMessage(message);
    }
}
