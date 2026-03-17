package tr.zeltuv.democracy.disease.infection;

import com.nexomc.nexo.api.NexoItems;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.model.infection.ConsumptionData;
import tr.zeltuv.democracy.utils.Keys;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.Optional;
import java.util.StringJoiner;

public class ConsumptionInfectionCriteria implements InfectionCriteria {

    public static final TypedKey<ItemStack> KEY_LAST_CONSUMED_ITEM =
            new TypedKey<>(ItemStack.class, Keys.create("last-consumed-item"));

    private final ConsumptionData data;
    private final TextReplacementConfig itemReplacements;

    public ConsumptionInfectionCriteria(@Nonnull ConsumptionData data) {
        this.data = data;
        this.itemReplacements = itemReplacementsFor(data);
    }

    private static TextReplacementConfig itemReplacementsFor(@Nonnull ConsumptionData data) {
        StringJoiner joiner = new StringJoiner(", ");
        for (Material material : data.items()) {
            String materialName = material.name().replace("_", " ").toLowerCase(Locale.ENGLISH);
            joiner.add(Utils.toTitleCase(materialName));
        }
        for (String nexoId : data.nexoItems()) {
            joiner.add(nexoId);
        }
        return TextReplacementConfig.builder()
                .matchLiteral("%item%")
                .replacement(joiner.toString())
                .build();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Optional<ItemStack> lastConsumed = subject.transientKVStore().value(KEY_LAST_CONSUMED_ITEM);
        if (lastConsumed.isEmpty()) {
            return false;
        }
        ItemStack itemStack = lastConsumed.get();
        String nexoId = NexoItems.idFromItem(itemStack);
        if (nexoId != null) {
            return this.data.nexoItems().contains(nexoId);
        }
        return this.data.items().contains(itemStack.getType());
    }

    @Nonnull
    @Override
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.messageFor("consume-method-info").replaceText(this.itemReplacements);
    }
}
