package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.model.infection.DamageCriteriaData;
import tr.zeltuv.democracy.utils.DamageCache;
import tr.zeltuv.democracy.utils.Keys;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

public class DamageCriteria implements InfectionCriteria {

    public static final TypedKey<DamageCache> KEY_DAMAGE_CACHE =
            new TypedKey<>(DamageCache.class, Keys.create("recent-damage"));

    private static final NumberFormat DAMAGE_FORMAT = new DecimalFormat("##.##");

    private final DamageCriteriaData data;

    private final TextReplacementConfig replacements;

    public DamageCriteria(@Nonnull DamageCriteriaData data) {
        this.data = data;
        this.replacements = replacementsFor(data);
    }

    private static TextReplacementConfig replacementsFor(@Nonnull DamageCriteriaData data) {
        StringJoiner joiner = new StringJoiner(", ");
        for (Map.Entry<EntityDamageEvent.DamageCause, Double> entry : data.damageCauses().entrySet()) {
            EntityDamageEvent.DamageCause damageCause = entry.getKey();
            String damage = DAMAGE_FORMAT.format(entry.getValue());
            String damageCauseName = damageCause.name().replace("_", " ").toLowerCase(Locale.ENGLISH);
            String text = damageCauseName + " (" + damage + " hp)";
            joiner.add(text);
        }
        return TextReplacementConfig.builder()
                .matchLiteral("%list%")
                .replacement(joiner.toString())
                .build();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Optional<DamageCache> optional = subject.keyValueStore().value(KEY_DAMAGE_CACHE);
        if (optional.isEmpty()) {
            return false;
        }
        Player player = subject.getPlayer();
        DamageCache damageCache = optional.get();
        var entries = damageCache.damageValues(player.getUniqueId()).entrySet();
        for (Map.Entry<EntityDamageEvent.DamageCause, Double> entry : entries) {
            EntityDamageEvent.DamageCause cause = entry.getKey();
            double actualDamage = entry.getValue();
            double minDamage = this.data.damageCauses().getOrDefault(cause, 0D);
            if (actualDamage >= minDamage) {
                return true;
            }
        }
        return false;
    }

    @NotNull
    @Override
    public Component buildInfectionMessage() {
        return Configuration.message("damage-method-info", false).replaceText(this.replacements);
    }
}
