package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.Utils;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ConsumptionInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<ConsumedItem> KEY_LAST_CONSUMED_ITEM =
            new TypedKey<>(Keys.create("last-consumed-item"));

    private final ConsumptionData data;
    private final String itemsText;

    public ConsumptionInfectionCriteria(@NotNull ConsumptionData data) {
        this.data = data;
        this.itemsText = Stream.concat(
                data.items().stream().map(material -> Utils.readableName(material.name())),
                data.nexoItems().stream()).collect(Collectors.joining(", "));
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

    @NotNull
    @Override
    public Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.consume", Placeholder.unparsed("item", this.itemsText));
    }
}
