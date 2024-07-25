package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.context.CommandContext;
import tr.zeltuv.democracy.basin.WashBasinController;
import tr.zeltuv.democracy.localization.MessageContainer;

import javax.annotation.Nonnull;

public class SetBasinCommand<C> implements CloudCommand<C> {

    private final MessageContainer messageContainer;
    private final WashBasinController washBasinController;

    public SetBasinCommand(@Nonnull WashBasinController washBasinController,
                           @Nonnull MessageContainer messageContainer) {
        this.washBasinController = washBasinController;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("setbasin")
                .permission("democracyhealth.admin.cure")
                .handler(this::handleCommand);
    }

    private void handleCommand(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        if (!(sender instanceof Player player)) {
            sender.sendMessage(this.messageContainer.prefixedMessageFor("command.player-only"));
            return;
        }
        Block block = player.getTargetBlockExact(10, FluidCollisionMode.ALWAYS);
        if (block == null) {
            player.sendMessage(this.messageContainer.prefixedMessageFor("command.setbasin.not-cauldron"));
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
