package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.Optional;
import java.util.StringJoiner;

public class ConsumptionInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<ConsumedItem> KEY_LAST_CONSUMED_ITEM =
            new TypedKey<>(ConsumedItem.class, Keys.create("last-consumed-item"));

    private final ConsumptionData data;
    private final String itemsText;

    public ConsumptionInfectionCriteria(@Nonnull ConsumptionData data) {
        this.data = data;
        StringJoiner joiner = new StringJoiner(", ");
        for (Material material : data.items()) {
            String materialName = material.name().replace("_", " ").toLowerCase(Locale.ENGLISH);
            joiner.add(Utils.toTitleCase(materialName));
        }
        for (String nexoId : data.nexoItems()) {
            joiner.add(nexoId);
        }
        this.itemsText = joiner.toString();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Optional<ConsumedItem> lastConsumed = subject.transientKVStore().value(KEY_LAST_CONSUMED_ITEM);
        if (lastConsumed.isEmpty()) {
            return false;
        }
        ConsumedItem item = lastConsumed.get();
        if (item.nexoId() != null) {
            return this.data.nexoItems().contains(item.nexoId());
        }
        return this.data.items().contains(item.type());
    }

    @Nonnull
    @Override
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.consume", Placeholder.unparsed("item", this.itemsText));
    }
}
