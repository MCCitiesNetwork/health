package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class ListSymptomsCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Void> DETAILED_FLAG = CommandFlag.builder("detailed")
            .withAliases("d")
            .build();

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Symptom> symptomRegistry;

    public ListSymptomsCommand(@Nonnull GameModelRegistry<Symptom> symptomRegistry,
                               @Nonnull MessageContainer messageContainer) {
        this.symptomRegistry = symptomRegistry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal("symptoms")
                .flag(DETAILED_FLAG)
                .permission("democracyhealth.user.list.symptoms")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component symptomHeader = this.messageContainer.messageFor("messages.symptom-list.header");
        Component symptomsList;
        if (context.flags().isPresent(DETAILED_FLAG)) {
            symptomsList = CommandUtil.buildSymptomInfoListMessage(this.messageContainer,
                    this.symptomRegistry.values());
        } else {
            symptomsList = CommandUtil.buildSymptomListMessage(this.messageContainer,
                    this.symptomRegistry.values());
        }
        sender.sendMessage(symptomHeader.appendNewline().append(symptomsList));
    }
}
