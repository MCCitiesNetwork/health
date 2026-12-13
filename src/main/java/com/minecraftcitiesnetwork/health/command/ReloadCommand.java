package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.DiseasePlugin;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;

import java.util.concurrent.Executor;


public class ReloadCommand implements CloudCommand {

    private final MessageContainer messageContainer;
    private final DiseasePlugin plugin;
    private final Executor mainThreadExecutor;

    public ReloadCommand(@NotNull MessageContainer messageContainer,
                         @NotNull Executor mainThreadExecutor,
                         @NotNull DiseasePlugin plugin) {
        this.messageContainer = messageContainer;
        this.plugin = plugin;
        this.mainThreadExecutor = mainThreadExecutor;
    }

    @NotNull
    @Override
    public Command.Builder<CommandSourceStack> configure(@NotNull Command.Builder<CommandSourceStack> builder) {
        return builder.literal("reload")
                .permission(Permissions.RELOAD)
                .handler(this::handleCommand);
    }

    private void handleCommand(@NotNull CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.sender().getSender();
        sender.sendMessage(this.messageContainer.prefixedMessageFor("reload.commencing"));
        this.plugin.reload().whenComplete((unused, exception) -> notifyReloadResult(sender, exception == null));
    }

    private void notifyReloadResult(@NotNull CommandSender sender, boolean succeeded) {
        if (!this.plugin.isEnabled()) {
            return;
        }
        String key = succeeded ? "reload.complete" : "reload.failed";
        this.mainThreadExecutor.execute(() -> sender.sendMessage(this.messageContainer.prefixedMessageFor(key)));
    }
}
