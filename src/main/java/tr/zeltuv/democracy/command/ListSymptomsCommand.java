package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.Command;
import org.incendo.cloud.bean.CommandBean;
import org.incendo.cloud.bean.CommandProperties;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.context.CommandContext;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class ListSymptomsCommand<C> extends CommandBean<C> {

    private final GameModelRegistry<Symptom> symptomRegistry;

    public ListSymptomsCommand(@Nonnull GameModelRegistry<Symptom> symptomRegistry) {
        this.symptomRegistry = symptomRegistry;
    }

    @Override
    protected @NonNull CommandProperties properties() {
        return CommandProperties.of("list symptoms");
    }

    @Override
    protected Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal("symptoms")
                .permission("democracyhealth.user.list.symptoms")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        Component symptomHeader = Component.text("messages.symptom-list.header");
        Component symptomsList = CommandUtil.buildSymptomListMessage(this.symptomRegistry.values());
        sender.sendMessage(symptomHeader.append(symptomsList));
    }
}
