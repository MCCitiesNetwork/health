package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.disease.model.infection.MobDamageData;
import tr.zeltuv.democracy.listener.EntityDamageIncident;
import tr.zeltuv.democracy.utils.Keys;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.store.KeyValueStore;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class MobDamageInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<EntityDamageIncident> KEY_ENTITY_DAMAGE_INCIDENT =
            new TypedKey<>(EntityDamageIncident.class, Keys.create("last-entity-damage"));

    private final MobDamageData data;
    private final TextReplacementConfig replacements;

    public MobDamageInfectionCriteria(@Nonnull MobDamageData data) {
        this.data = data;
        this.replacements = replacementsFor(data);
    }

    private static TextReplacementConfig replacementsFor(@Nonnull MobDamageData data) {
        List<TextComponent> entityNames = data.entityTypes().stream().map(EntityType::name)
                .map(name -> name.replace("_", " ").toLowerCase(Locale.ENGLISH))
                .map(Utils::toTitleCase)
                .map(Component::text)
                .toList();
        return TextReplacementConfig.builder()
                .matchLiteral("%entity%")
                .replacement(CommandUtil.toCommaSeparated(entityNames))
                .build();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        KeyValueStore keyValueStore = subject.transientKVStore();
        Optional<EntityDamageIncident> optional = keyValueStore.value(KEY_ENTITY_DAMAGE_INCIDENT);
        if (optional.isEmpty()) {
            return false;
        }
        EntityDamageIncident incident = optional.get();
        if (!this.data.entityTypes().contains(incident.source().getType())) {
            return false;
        }
        return incident.damage() >= this.data.damageMinThreshold();
    }

    @Nonnull
    @Override
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.messageFor("mobdamage-method-info").replaceText(this.replacements);
    }
}
