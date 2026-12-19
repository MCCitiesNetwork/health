package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.ParserDescriptor;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.command.util.ModelView;
import com.minecraftcitiesnetwork.health.command.util.RegistryParser;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;


public class InfoGameModelCommand<T extends Identifiable> implements CloudCommand {

    private static final CommandFlag<Void> SIMPLE_FLAG = CommandFlag.builder("simple")
            .withAliases("s")
            .build();

    private final ModelView<T> view;
    private final String permission;
    private final MessageContainer messageContainer;
    private final CloudKey<T> modelKey;
    private final ParserDescriptor<CommandSourceStack, T> registryParser;

    public InfoGameModelCommand(
            @NotNull ModelView<T> view,
            @NotNull String permission,
            @NotNull GameModelRegistry<T> registry,
            @NotNull MessageContainer messageContainer) {
        this.view = view;
        this.permission = permission;
        this.messageContainer = messageContainer;
        this.modelKey = CloudKey.of(view.name(), view.type());
        this.registryParser = RegistryParser.registryParser(view.type(), registry, messageContainer);
    }

    @Override
    public Command.Builder<CommandSourceStack> configure(Command.Builder<CommandSourceStack> builder) {
        return builder.literal("info")
                .literal(this.view.name())
                .permission(this.permission)
                .required(this.modelKey, this.registryParser)
                .flag(SIMPLE_FLAG)
                .handler(this::handle);
    }

    private void handle(@NotNull CommandContext<CommandSourceStack> context) {
        T model = context.get(this.modelKey);
        context.sender().getSender().sendMessage(context.flags().isPresent(SIMPLE_FLAG)
                ? this.view.row(this.messageContainer, model)
                : this.view.info(this.messageContainer, model));
    }
}
