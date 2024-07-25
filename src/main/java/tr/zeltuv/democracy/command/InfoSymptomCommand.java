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
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class InfoSymptomCommand<C> implements CloudCommand<C> {

    private static final CommandFlag<Void> DETAILED_FLAG = CommandFlag.builder("detailed")
            .withAliases("detailed")
            .build();
    
    private static final CloudKey<Symptom> SYMPTOM_KEY = CloudKey.of("symptom", Symptom.class);

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Symptom> symptomRegistry;

    public InfoSymptomCommand(@Nonnull GameModelRegistry<Symptom> symptomRegistry,
                              @Nonnull MessageContainer messageContainer) {
        this.symptomRegistry = symptomRegistry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("info")
                .literal("symptoms")
                .required(SYMPTOM_KEY, RegistryParser.registryParser(Symptom.class, this.symptomRegistry))
                .flag(DETAILED_FLAG)
                .permission("democracyhealth.user.list.symptoms")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        Component message;
        Symptom symptom = context.get(SYMPTOM_KEY);
        if (context.flags().isPresent(DETAILED_FLAG)) {
            message = CommandUtil.buildSymptomInfoMessage(this.messageContainer, symptom);
        } else {
            message = CommandUtil.buildSymptomMessage(this.messageContainer, symptom);
        }
        sender.sendMessage(message);
    }
}
