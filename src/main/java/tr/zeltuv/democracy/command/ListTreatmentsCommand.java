package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class ListTreatmentsCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Void> DETAILED_FLAG = CommandFlag.builder("detailed")
            .withAliases("d")
            .build();

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final GameModelRegistry<Disease> diseaseRegistry;

    public ListTreatmentsCommand(
            @Nonnull GameModelRegistry<Treatment> treatmentRegistry,
            @Nonnull GameModelRegistry<Disease> diseaseRegistry,
            @Nonnull MessageContainer messageContainer) {
        this.treatmentRegistry = treatmentRegistry;
        this.diseaseRegistry = diseaseRegistry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal("treatments")
                .flag(DETAILED_FLAG)
                .permission("democracyhealth.user.list.treatments")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component treatmentHeader = Component.text("messages.treatment-list.header");
        Component treatmentList;
        if (context.flags().isPresent(DETAILED_FLAG)) {
            treatmentList = CommandUtil.buildTreatmentInfoListMessage(this.messageContainer,
                    this.diseaseRegistry,
                    this.treatmentRegistry.values());
        } else {
            treatmentList = CommandUtil.buildTreatmentListMessage(this.messageContainer,
                    this.treatmentRegistry.values());
        }
        sender.sendMessage(treatmentHeader.appendNewline().append(treatmentList));
    }
}
