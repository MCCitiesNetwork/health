package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.command.util.RegistryParser;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class InfoDiseaseCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Void> DETAILED_FLAG = CommandFlag.builder("detailed")
            .withAliases("d")
            .build();

    private static final CloudKey<Disease> DISEASE_KEY = CloudKey.of("disease", Disease.class);

    private final MessageContainer messageContainer;
    private final GameModelRegistry<Disease> diseaseRegistry;

    public InfoDiseaseCommand(@Nonnull GameModelRegistry<Disease> diseaseRegistry,
                              @Nonnull MessageContainer messageContainer) {
        this.diseaseRegistry = diseaseRegistry;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("info")
                .literal("disease")
                .required(DISEASE_KEY, RegistryParser.registryParser(Disease.class, this.diseaseRegistry))
                .flag(DETAILED_FLAG)
                .permission("democracyhealth.user.list.diseases")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component message;
        Disease disease = context.get(DISEASE_KEY);
        if (context.flags().isPresent(DETAILED_FLAG)) {
            message = CommandUtil.buildDiseaseInfoMessage(this.messageContainer, disease);
        } else {
            message = CommandUtil.buildDiseaseMessage(this.messageContainer, disease);
        }
        sender.sendMessage(message);
    }
}
