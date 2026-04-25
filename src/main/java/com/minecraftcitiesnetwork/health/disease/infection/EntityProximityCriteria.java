package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;
import com.minecraftcitiesnetwork.health.utils.Utils;

import javax.annotation.Nonnull;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;

public class EntityProximityCriteria implements InfectionCriteria {

    private final EntityProximityData data;
    private final String entityListText;

    public EntityProximityCriteria(@Nonnull EntityProximityData data) {
        this.data = data;
        StringJoiner joiner = new StringJoiner(", ");
        for (Map.Entry<EntityType, Integer> entry : data.entityProximities().entrySet()) {
            EntityType entityType = entry.getKey();
            String proximity = NumberFormat.getIntegerInstance(Locale.ENGLISH).format(entry.getValue());
            String entityTypeName = entityType.name().replace("_", " ").toLowerCase(Locale.ENGLISH);
            String text = Utils.toTitleCase(entityTypeName) + " (" + proximity + ") blocks";
            joiner.add(text);
        }
        this.entityListText = joiner.toString();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Player player = subject.getPlayer();
        Location location = player.getLocation();
        Map<EntityType, Integer> proximities = this.data.entityProximities();
        int maxRadius = proximities.values().stream().max(Integer::compare).orElse(-1);
        if (maxRadius == -1) {
            return false;
        }
        Collection<? extends Entity> nearbyEntities = location.getNearbyLivingEntities(maxRadius);
        return nearbyEntities.stream().anyMatch(entity -> proximities.containsKey(entity.getType()));
    }

    @Nonnull
    @Override
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.proximity", Placeholder.unparsed("list", this.entityListText));
    }
}
