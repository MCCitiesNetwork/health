package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.listener.EntityDamageIncident;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.store.KeyValueStore;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import java.util.Optional;
import java.util.stream.Collectors;

public class MobDamageInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<EntityDamageIncident> KEY_ENTITY_DAMAGE_INCIDENT =
            new TypedKey<>(Keys.create("last-entity-damage"));

    private final MobDamageData data;
    private final String entityListText;

    public MobDamageInfectionCriteria(@NotNull MobDamageData data) {
        this.data = data;
        this.entityListText = data.entityTypes().stream()
                .map(type -> Utils.readableName(type.name()))
                .collect(Collectors.joining(", "));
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

    @NotNull
    @Override
    public Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.mobdamage",
                Placeholder.unparsed("entity", this.entityListText));
    }
}
