package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.Command;
import org.incendo.cloud.bean.CommandBean;
import org.incendo.cloud.bean.CommandProperties;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.context.CommandContext;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class ListDiseasesCommand<C> extends CommandBean<C> {

    private final GameModelRegistry<Disease> diseaseRegistry;

    public ListDiseasesCommand(@Nonnull GameModelRegistry<Disease> diseaseRegistry) {
        this.diseaseRegistry = diseaseRegistry;
    }

    @Override
    protected @NonNull CommandProperties properties() {
        return CommandProperties.of("list diseases");
    }

    @Override
    protected Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("list")
                .literal("diseases")
                .permission("democracyhealth.user.list.diseases")
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        Component header = Component.text("messages.list-diseases.header");
        Component diseasesHeader = CommandUtil.buildDiseaseListMessage(this.diseaseRegistry.values());
        sender.sendMessage(header.append(diseasesHeader));
    }
}
