package tr.zeltuv.democracy.command;

import net.kyori.adventure.text.Component;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.incendo.cloud.Command;
import org.incendo.cloud.bean.CommandBean;
import org.incendo.cloud.bean.CommandProperties;
import org.incendo.cloud.bukkit.BukkitCommandContextKeys;
import org.incendo.cloud.context.CommandContext;
import tr.zeltuv.democracy.basin.WashBasinController;
import tr.zeltuv.democracy.database.BlockDatabaseAdapter;

import javax.annotation.Nonnull;

public class SetBasinCommand<C> extends CommandBean<C> {

    private final WashBasinController washBasinController;

    public SetBasinCommand(@Nonnull WashBasinController washBasinController) {
        this.washBasinController = washBasinController;
    }

    @Override
    protected @NonNull CommandProperties properties() {
        return CommandProperties.of("setbasin");
    }

    @Override
    protected Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("setbasin")
                .permission("democracyhealth.admin.cure")
                .handler(this::handleCommand);
    }

    private void handleCommand(@Nonnull CommandContext<C> context) {
        CommandSender sender = context.get(BukkitCommandContextKeys.BUKKIT_COMMAND_SENDER);
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("command.player-only"));
            return;
        }
        Block block = player.getTargetBlockExact(10, FluidCollisionMode.ALWAYS);
        if (block == null) {
            player.sendMessage(Component.text("setbasin.not-cauldron"));
            return;
        }
        if (block.getType().equals(Material.CAULDRON) || block.getType().equals(Material.WATER_CAULDRON)) {
            this.washBasinController.addPositionAsync(block.getLocation());
            player.sendMessage(Component.text("Wash basin added!"));
        } else {
            player.sendMessage(Component.text("setbasin.not-cauldron"));
        }
    }
}
