package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;
import com.minecraftcitiesnetwork.health.utils.DamageCache;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

public class DamageInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<DamageCache> KEY_DAMAGE_CACHE =
            new TypedKey<>(DamageCache.class, Keys.create("recent-damage"));

    private static final NumberFormat DAMAGE_FORMAT = new DecimalFormat("##.##");

    private final DamageData data;
    private final String damageListText;

    public DamageInfectionCriteria(@Nonnull DamageData data) {
        this.data = data;
        StringJoiner joiner = new StringJoiner(", ");
        for (Map.Entry<EntityDamageEvent.DamageCause, Double> entry : data.damageCauses().entrySet()) {
            EntityDamageEvent.DamageCause damageCause = entry.getKey();
            String damage = DAMAGE_FORMAT.format(entry.getValue());
            String damageCauseName = damageCause.name().replace("_", " ").toLowerCase(Locale.ENGLISH);
            String text = damageCauseName + " (" + damage + " hp)";
            joiner.add(text);
        }
        this.damageListText = joiner.toString();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Optional<DamageCache> optional = subject.transientKVStore().value(KEY_DAMAGE_CACHE);
        if (optional.isEmpty()) {
            return false;
        }
        Player player = subject.getPlayer();
        DamageCache damageCache = optional.get();
        var sustainedDamage = damageCache.damageValues(player.getUniqueId());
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
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.damage", Placeholder.unparsed("list", this.damageListText));
    }
}
