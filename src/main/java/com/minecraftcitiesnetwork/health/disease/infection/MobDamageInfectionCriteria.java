package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.listener.EntityDamageIncident;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class MobDamageInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<EntityDamageIncident> KEY_ENTITY_DAMAGE_INCIDENT =
            new TypedKey<>(EntityDamageIncident.class, Keys.create("last-entity-damage"));

    private final MobDamageData data;
    private final Component entityListComponent;

    public MobDamageInfectionCriteria(@Nonnull MobDamageData data) {
        this.data = data;
        List<TextComponent> entityNames = data.entityTypes().stream().map(EntityType::name)
                .map(name -> name.replace("_", " ").toLowerCase(Locale.ENGLISH))
                .map(Utils::toTitleCase)
                .map(Component::text)
                .toList();
        this.entityListComponent = CommandUtil.toCommaSeparated(entityNames);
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
        return messageContainer.template("infection-method-info.mobdamage",
                Placeholder.component("entity", this.entityListComponent));
    }
}
