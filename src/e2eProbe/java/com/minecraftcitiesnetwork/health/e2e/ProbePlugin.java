package com.minecraftcitiesnetwork.health.e2e;

import com.minecraftcitiesnetwork.health.api.event.TreatmentCuredEvent;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Test-only plugin for the end-to-end server. {@code /probe} (console only) prints state that neither a
 * player nor another command shows. Every reply starts with {@code probe: }.
 */
public final class ProbePlugin extends JavaPlugin implements Listener {

    /** Patient name to "treater treatment", from Health's public event. */
    private final Map<String, String> cures = new HashMap<>();

    /** Player name to the last entity that hurt them. */
    private final Map<String, String> attackers = new HashMap<>();

    /** Player name to how often they have been hurt. */
    private final Map<String, Integer> hits = new HashMap<>();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                event -> event.registrar().register("probe", "Health e2e probe", new ProbeCommand()));
    }

    @EventHandler
    public void onCured(@NotNull TreatmentCuredEvent event) {
        this.cures.put(event.getPatient().getName(), event.getTreater().getName() + " " + event.getTreatmentId());
    }

    @EventHandler
    public void onDamage(@NotNull EntityDamageEvent event) {
        this.hits.merge(event.getEntity().getName(), 1, Integer::sum);
    }

    @EventHandler
    public void onHurt(@NotNull EntityDamageByEntityEvent event) {
        this.attackers.put(event.getEntity().getName(), event.getDamager().getName());
    }

    private final class ProbeCommand implements BasicCommand {

        @Override
        public void execute(@NotNull CommandSourceStack source, @NotNull String[] args) {
            CommandSender sender = source.getSender();
            if (sender instanceof Player) {
                return;
            }
            try {
                sender.sendPlainMessage("probe: " + run(args));
            } catch (IllegalArgumentException ex) {
                sender.sendPlainMessage("probe: error " + ex.getMessage());
            }
        }
    }

    @NotNull
    private String run(@NotNull String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("usage: perm|cured|hurtby|hits|health|effects|glowing|dropped <player> [value]");
        }
        if (args[0].equals("cured")) {
            return this.cures.getOrDefault(args[1], "none");
        }
        if (args[0].equals("hurtby")) {
            return this.attackers.getOrDefault(args[1], "none");
        }
        if (args[0].equals("hits")) {
            return String.valueOf(this.hits.getOrDefault(args[1], 0));
        }
        Player player = Bukkit.getPlayerExact(args[1]);
        if (player == null) {
            throw new IllegalArgumentException("no player " + args[1]);
        }
        return switch (args[0]) {
            case "perm" -> String.valueOf(player.hasPermission(args[2]));
            case "health" -> String.valueOf(player.getHealth());
            case "glowing" -> String.valueOf(player.isGlowing());
            case "effects" -> player.getActivePotionEffects().stream()
                    .map(PotionEffect::getType)
                    .map(type -> type.getKey().getKey())
                    .sorted()
                    .collect(Collectors.joining(",", "[", "]"));
            case "dropped" -> {
                Material material = Material.valueOf(args[2].toUpperCase(Locale.ROOT));
                long count = player.getNearbyEntities(8, 8, 8).stream()
                        .filter(entity -> entity.getType() == EntityType.ITEM)
                        .filter(entity -> isItem(entity, material))
                        .count();
                yield String.valueOf(count);
            }
            default -> throw new IllegalArgumentException("unknown probe " + args[0]);
        };
    }

    private static boolean isItem(@NotNull Entity entity, @NotNull Material material) {
        return entity instanceof Item item && item.getItemStack().getType() == material;
    }
}
