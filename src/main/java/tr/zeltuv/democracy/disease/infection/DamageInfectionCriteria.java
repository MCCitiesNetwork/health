package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.model.infection.DamageData;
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

public class DamageInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<DamageCache> KEY_DAMAGE_CACHE =
            new TypedKey<>(DamageCache.class, Keys.create("recent-damage"));

    private static final NumberFormat DAMAGE_FORMAT = new DecimalFormat("##.##");

    private final DamageData data;

    private final TextReplacementConfig replacements;

    public DamageInfectionCriteria(@Nonnull DamageData data) {
        this.data = data;
        this.replacements = replacementsFor(data);
    }

    private static TextReplacementConfig replacementsFor(@Nonnull DamageData data) {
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
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.messageFor("damage-method-info").replaceText(this.replacements);
    }
}
