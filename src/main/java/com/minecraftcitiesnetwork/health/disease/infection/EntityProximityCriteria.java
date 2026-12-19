package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;
import com.minecraftcitiesnetwork.health.utils.Utils;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

public class EntityProximityCriteria implements InfectionCriteria {

    private final EntityProximityData data;
    private final String entityListText;

    public EntityProximityCriteria(@NotNull EntityProximityData data) {
        this.data = data;
        this.entityListText = data.entityProximities().entrySet().stream()
                .map(entry -> Utils.readableName(entry.getKey().name()) + " (" + entry.getValue() + ") blocks")
                .collect(Collectors.joining(", "));
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Player player = subject.getPlayer();
        Location location = player.getLocation();
        Map<EntityType, Integer> proximities = this.data.entityProximities();
        int maxRadius = Collections.max(proximities.values());
        Collection<? extends Entity> nearbyEntities = location.getNearbyLivingEntities(maxRadius);
        return nearbyEntities.stream().anyMatch(entity -> {
            Integer radius = proximities.get(entity.getType());
            return radius != null
                    && BoundingBox.of(location, radius, radius, radius).overlaps(entity.getBoundingBox());
        });
    }

    @NotNull
    @Override
    public Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.proximity", Placeholder.unparsed("list", this.entityListText));
    }
}
