package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.utils.ExecutorUtil;

import javax.annotation.Nonnull;

public class ReloadCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private final MessageContainer messageContainer;
    private final DiseasePlugin plugin;
    private final ExecutorUtil executorUtil;

    public ReloadCommand(@Nonnull MessageContainer messageContainer,
                         @Nonnull ExecutorUtil executorUtil,
                         @Nonnull DiseasePlugin plugin) {
        this.messageContainer = messageContainer;
        this.plugin = plugin;
        this.executorUtil = executorUtil;
    }

    @NotNull
    @Override
    public Command.Builder<C> configure(@NotNull Command.Builder<C> builder) {
        return builder.literal("reload")
                .permission("democracyhealth.admin.reload")
                .handler(this::handleCommand);
    }

    private void handleCommand(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Component message = this.messageContainer.prefix().append(Component.text("Commencing reload..."));
        sender.sendMessage(message);
        this.plugin.reload().thenAccept(unused -> notifyReloadResult(sender));
    }

    private void notifyReloadResult(@Nonnull CommandSender sender) {
        if (!this.plugin.isEnabled()) {
            sender.sendMessage("Something went wrong when reloading, check the console!");
            return;
        }
        this.executorUtil.runSync(() -> {
            Component prefix = this.messageContainer.prefix();
            sender.sendMessage(prefix.append(Component.text("Reload complete!")));
        });
    }
}
