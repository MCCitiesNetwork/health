package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.Command;
import org.incendo.cloud.bean.CommandBean;
import org.incendo.cloud.bean.CommandProperties;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.context.CommandContext;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class ListTreatmentsCommand<C> extends CommandBean<C> {

    private final GameModelRegistry<Treatment> treatmentRegistry;

    public ListTreatmentsCommand(@Nonnull GameModelRegistry<Treatment> treatmentRegistry) {
        this.treatmentRegistry = treatmentRegistry;
    }

    @Override
    protected @NonNull CommandProperties properties() {
        return CommandProperties.of("list treatments");
    }

    @Override
    protected Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal("treatments")
                .permission("democracyhealth.user.list.treatments")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        Component treatmentHeader = Component.text("messages.treatment-list.header");
        Component symptomsList = CommandUtil.buildTreatmentListMessage(this.treatmentRegistry.values());
        sender.sendMessage(treatmentHeader.append(symptomsList));
    }
}
