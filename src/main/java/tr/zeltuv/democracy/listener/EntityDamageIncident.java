package tr.zeltuv.democracy.listener;

import org.bukkit.entity.Entity;

import javax.annotation.Nonnull;

public record EntityDamageIncident(@Nonnull Entity source, double damage) {
}
