package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import org.jetbrains.annotations.NotNull;


public class SetBasinCommand implements CloudCommand {

    private final MessageContainer messageContainer;
    private final WashBasinController washBasinController;

    public SetBasinCommand(@NotNull WashBasinController washBasinController,
                           @NotNull MessageContainer messageContainer) {
        this.washBasinController = washBasinController;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<CommandSourceStack> configure(Command.Builder<CommandSourceStack> builder) {
        return builder.literal("setbasin")
                .permission(Permissions.SET_BASIN)
                .handler(this::handleCommand);
    }

    private void handleCommand(@NotNull CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.sender().getSender();
        if (!(sender instanceof Player player)) {
            sender.sendMessage(this.messageContainer.prefixedMessageFor("command.player-only"));
            return;
        }
        Block block = player.getTargetBlockExact(10, FluidCollisionMode.ALWAYS);
        if (block == null) {
            player.sendMessage(this.messageContainer.prefixedMessageFor("command.setbasin.no-block"));
            return;
        }
        if (block.getType().equals(Material.CAULDRON) || block.getType().equals(Material.WATER_CAULDRON)) {
            this.washBasinController.addPositionAsync(block.getLocation());
            player.sendMessage(this.messageContainer.prefixedMessageFor("command.setbasin.basin-added"));
        } else {
            player.sendMessage(this.messageContainer.prefixedMessageFor("command.setbasin.not-cauldron"));
        }
    }
}
