package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;

import java.util.List;

public class HelpCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    /**
     * One line of {@code /health help}, shown only to senders holding {@code permission}.
     * Declaration order is display order, and every command registered in
     * {@link com.minecraftcitiesnetwork.health.manager.impl.CommandManager} needs an entry here.
     */
    private record Entry(@NotNull String messageKey, @NotNull String permission) {
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("help.entry.symptoms", Permissions.SYMPTOMS),
            new Entry("help.entry.sideeffects", Permissions.SIDE_EFFECTS),
            new Entry("help.entry.vaccines", Permissions.VACCINES),
            new Entry("help.entry.bloodtest", Permissions.BLOOD_TEST),
            new Entry("help.entry.temperature", Permissions.TEMPERATURE),
            new Entry("help.entry.list", Permissions.LIST),
            new Entry("help.entry.info", Permissions.LIST),
            new Entry("help.entry.treat", Permissions.TREAT),
            new Entry("help.entry.givedisease", Permissions.GIVE_DISEASE),
            new Entry("help.entry.setbasin", Permissions.SET_BASIN),
            new Entry("help.entry.reload", Permissions.RELOAD));

    private final MessageContainer messageContainer;

    public HelpCommand(@NotNull MessageContainer messageContainer) {
        this.messageContainer = messageContainer;
    }


    @NotNull
    @Override
    public Command.Builder<C> configure(@NotNull Command.Builder<C> builder) {
        return builder.literal("help").handler(this::handle);
    }

    public void handle(@NotNull CommandContext<C> context) {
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
