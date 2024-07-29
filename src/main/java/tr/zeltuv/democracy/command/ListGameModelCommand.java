package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;

public class ListGameModelCommand<C extends CommandSourceStack, T extends Identifiable> implements CloudCommand<C> {

    private static final CommandFlag<Void> SIMPLE_FLAG = CommandFlag.builder("simple")
            .withAliases("s")
            .build();

    private final MessageContainer messageContainer;
    private final GameModelRegistry<T> registry;
    private final CommandUtil.MessageProvider<T> simpleMessageProvider;
    private final CommandUtil.MessageProvider<T> detailedMessageProvider;
    private final String name;
    private final String permission;
    private final String headerKey;


    public ListGameModelCommand(
            @Nonnull String name,
            @Nonnull String permission,
            @Nonnull GameModelRegistry<T> registry,
            @Nonnull MessageContainer messageContainer,
            @Nonnull String headerMessageKey,
            @Nonnull CommandUtil.MessageProvider<T> simpleMessageProvider,
            @Nonnull CommandUtil.MessageProvider<T> detailedMessageProvider
    ) {
        this.name = name;
        this.permission = permission;
        this.headerKey = headerMessageKey;
        this.registry = registry;
        this.messageContainer = messageContainer;
        this.simpleMessageProvider = simpleMessageProvider;
        this.detailedMessageProvider = detailedMessageProvider;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal(this.name)
                .flag(SIMPLE_FLAG)
                .permission(this.permission)
                .handler(this::handle);
    }

    private @Nonnull CommandUtil.MessageProvider<T> getProvider(boolean simpleMode) {
        return simpleMode ? this.simpleMessageProvider : this.detailedMessageProvider;
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component treatmentHeader = this.messageContainer.messageFor(this.headerKey);
        boolean simpleMode = context.flags().isPresent(SIMPLE_FLAG);
        CommandUtil.MessageProvider<T> messageProvider = getProvider(simpleMode);
        Component listMessage = CommandUtil.buildListMessage(this.messageContainer,
                messageProvider,
                this.registry.values());
        sender.sendMessage(treatmentHeader.appendNewline().append(listMessage));
    }

}
