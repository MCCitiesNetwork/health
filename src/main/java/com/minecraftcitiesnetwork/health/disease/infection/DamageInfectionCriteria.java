package com.minecraftcitiesnetwork.health.disease.infection;

import com.minecraftcitiesnetwork.health.utils.Utils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import java.util.Map;
import java.util.stream.Collectors;

public class DamageInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<Map<EntityDamageEvent.DamageCause, Double>> KEY_RECENT_DAMAGE =
            new TypedKey<>(Keys.create("recent-damage"));

    private final DamageData data;
    private final String damageListText;

    public DamageInfectionCriteria(@NotNull DamageData data) {
        this.data = data;
        this.damageListText = data.damageCauses().entrySet().stream()
                .map(entry -> Utils.readableName(entry.getKey().name()) + " (" + Utils.format(entry.getValue()) + " hp)")
                .collect(Collectors.joining(", "));
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Map<EntityDamageEvent.DamageCause, Double> sustainedDamage =
                subject.transientKVStore().value(KEY_RECENT_DAMAGE).orElse(Map.of());
        for (Map.Entry<EntityDamageEvent.DamageCause, Double> entry : this.data.damageCauses().entrySet()) {
            double minDamage = entry.getValue();
            double actualDamage = sustainedDamage.getOrDefault(entry.getKey(), 0D);
            if (actualDamage >= minDamage) {
                return true;
            }
        }
        return false;
    }

    @NotNull
    @Override
    public Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.damage", Placeholder.unparsed("list", this.damageListText));
    }
}
