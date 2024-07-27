package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class ListDiseasesCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Void> DETAILED_FLAG = CommandFlag.builder("detailed")
            .withAliases("d")
            .build();

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Disease> diseaseRegistry;

    public ListDiseasesCommand(@Nonnull GameModelRegistry<Disease> diseaseRegistry,
                               @Nonnull MessageContainer messageContainer) {
        this.diseaseRegistry = diseaseRegistry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal("diseases")
                .flag(DETAILED_FLAG)
                .permission("democracyhealth.user.list.diseases")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component header = this.messageContainer.messageFor("messages.disease-list.header");
        Component listMessage;
        if (context.flags().isPresent(DETAILED_FLAG)) {
            listMessage = CommandUtil.buildDiseaseInfoListMessage(this.messageContainer, this.diseaseRegistry.values());
        } else {
            listMessage = CommandUtil.buildDiseaseListMessage(this.messageContainer, this.diseaseRegistry.values());
        }
        sender.sendMessage(header.appendNewline().append(listMessage));
    }
}
