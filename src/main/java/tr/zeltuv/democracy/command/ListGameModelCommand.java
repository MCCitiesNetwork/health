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

    private static final CommandFlag<Void> VERBOSE_FLAG = CommandFlag.builder("verbose")
            .withAliases("v")
            .build();

    private final MessageContainer messageContainer;
    private final GameModelRegistry<T> registry;
    /** Default: one line per entry, full details on hover. */
    private final CommandUtil.MessageProvider<T> compactListProvider;
    /** Full detail printed in chat for each entry (e.g. console). */
    private final CommandUtil.MessageProvider<T> verboseListProvider;
    private final String name;
    private final String permission;
    private final String headerKey;


    public ListGameModelCommand(
            @Nonnull String name,
            @Nonnull String permission,
            @Nonnull GameModelRegistry<T> registry,
            @Nonnull MessageContainer messageContainer,
            @Nonnull String headerMessageKey,
            @Nonnull CommandUtil.MessageProvider<T> compactListProvider,
            @Nonnull CommandUtil.MessageProvider<T> verboseListProvider
    ) {
        this.name = name;
        this.permission = permission;
        this.headerKey = headerMessageKey;
        this.registry = registry;
        this.messageContainer = messageContainer;
        this.compactListProvider = compactListProvider;
        this.verboseListProvider = verboseListProvider;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal(this.name)
                .flag(VERBOSE_FLAG)
                .permission(this.permission)
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component headerMessage = CommandUtil.sectionWithPrefix(this.messageContainer, this.headerKey);
        boolean verbose = context.flags().isPresent(VERBOSE_FLAG);
        CommandUtil.MessageProvider<T> messageProvider = verbose ? this.verboseListProvider : this.compactListProvider;
        Component listMessage = CommandUtil.buildListMessage(this.messageContainer,
                messageProvider,
                this.registry.values());
        sender.sendMessage(headerMessage.appendNewline().append(listMessage));
    }

}
