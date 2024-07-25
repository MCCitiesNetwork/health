package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.command.util.RegistryParser;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class InfoTreatmentCommand<C> implements CloudCommand<C> {

    private static final CommandFlag<Void> DETAILED_FLAG = CommandFlag.builder("detailed")
            .withAliases("detailed")
            .build();

    private static final CloudKey<Treatment> TREATMENT_KEY = CloudKey.of("treatment", Treatment.class);

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Disease> diseaseRegistry;
    private final GameModelRegistry<Treatment> treatmentRegistry;

    public InfoTreatmentCommand(@Nonnull GameModelRegistry<Treatment> treatmentRegistry,
                                @Nonnull GameModelRegistry<Disease> diseaseRegistry,
                                @Nonnull MessageContainer messageContainer) {
        this.treatmentRegistry = treatmentRegistry;
        this.diseaseRegistry = diseaseRegistry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("info")
                .literal("treatments")
                .required(TREATMENT_KEY, RegistryParser.registryParser(Treatment.class, this.treatmentRegistry))
                .flag(DETAILED_FLAG)
                .permission("democracyhealth.user.list.treatments")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        Component message;
        Treatment treatment = context.get(TREATMENT_KEY);
        if (context.flags().isPresent(DETAILED_FLAG)) {
            message = CommandUtil.buildTreatmentInfoMessage(this.messageContainer, this.diseaseRegistry, treatment);
        } else {
            message = CommandUtil.buildTreatmentMessage(this.messageContainer, treatment);
        }
        sender.sendMessage(message);
    }
}
