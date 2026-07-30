package com.minecraftcitiesnetwork.health.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;

import javax.annotation.Nonnull;
import java.util.List;

public class HelpCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    /**
     * One line of {@code /health help}, shown only to senders holding {@code permission}.
     * Declaration order is display order, and every command registered in
     * {@link com.minecraftcitiesnetwork.health.manager.impl.CommandManager} needs an entry here.
     */
    private record Entry(@Nonnull String messageKey, @Nonnull String permission) {
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("help.entry.symptoms", "health.user.symptoms"),
            new Entry("help.entry.sideeffects", "health.user.sideeffects"),
            new Entry("help.entry.vaccines", "health.user.vaccines"),
            new Entry("help.entry.bloodtest", "health.user.bloodtest"),
            new Entry("help.entry.temperature", "health.user.temperature"),
            new Entry("help.entry.list", "health.user.list"),
            new Entry("help.entry.info", "health.user.list"),
            new Entry("help.entry.treat", "health.admin.treat"),
            new Entry("help.entry.givedisease", "health.admin.givedisease"),
            new Entry("help.entry.setbasin", "health.admin.setbasin"),
            new Entry("help.entry.reload", "health.admin.reload"));

    private final MessageContainer messageContainer;

    public HelpCommand(@Nonnull MessageContainer messageContainer) {
        this.messageContainer = messageContainer;
    }


    @NotNull
    @Override
    public Command.Builder<C> configure(@NotNull Command.Builder<C> builder) {
        return builder.literal("help").handler(this::handle);
    }

    public void handle(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        List<Component> visible = ENTRIES.stream()
                .filter(entry -> sender.hasPermission(entry.permission()))
                .map(entry -> this.messageContainer.messageFor(entry.messageKey()))
                .toList();
        if (visible.isEmpty()) {
            sender.sendMessage(this.messageContainer.prefixedMessageFor("help.none"));
            return;
        }
        TextComponent.Builder builder = Component.text()
                .append(this.messageContainer.messageFor("help.header"));
        for (Component line : visible) {
            builder.appendNewline().append(line);
        }
        builder.appendNewline().append(this.messageContainer.messageFor("help.footer"));
        sender.sendMessage(builder.build());
    }
}
