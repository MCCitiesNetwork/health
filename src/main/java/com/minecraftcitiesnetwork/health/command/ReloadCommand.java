package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.DiseasePlugin;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.ExecutorUtil;


public class ReloadCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private final MessageContainer messageContainer;
    private final DiseasePlugin plugin;
    private final ExecutorUtil executorUtil;

    public ReloadCommand(@NotNull MessageContainer messageContainer,
                         @NotNull ExecutorUtil executorUtil,
                         @NotNull DiseasePlugin plugin) {
        this.messageContainer = messageContainer;
        this.plugin = plugin;
        this.executorUtil = executorUtil;
    }

    @NotNull
    @Override
    public Command.Builder<C> configure(@NotNull Command.Builder<C> builder) {
        return builder.literal("reload")
                .permission(Permissions.RELOAD)
                .handler(this::handleCommand);
    }

    private void handleCommand(@NotNull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        sender.sendMessage(this.messageContainer.prefixedMessageFor("reload.commencing"));
        this.plugin.reload().whenComplete((unused, exception) -> notifyReloadResult(sender, exception == null));
    }

    private void notifyReloadResult(@NotNull CommandSender sender, boolean succeeded) {
        if (!this.plugin.isEnabled()) {
            return;
        }
        String key = succeeded ? "reload.complete" : "reload.failed";
        this.executorUtil.runSync(() -> sender.sendMessage(this.messageContainer.prefixedMessageFor(key)));
    }
}
