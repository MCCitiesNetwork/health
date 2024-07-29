package tr.zeltuv.democracy.disease;

import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.model.ItemTreatmentModelData;
import tr.zeltuv.democracy.disease.model.SideEffectData;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ItemTreatment implements Treatment {

    private final ItemTreatmentModelData data;
    private final Set<Disease> curedDiseases;

    public ItemTreatment(@Nonnull GameModelRegistry<Disease> diseaseRegistry, @Nonnull ItemTreatmentModelData data) {
        this.data = data;
        this.curedDiseases = data.curableDiseases().stream()
                .map(diseaseRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toUnmodifiableSet());
    }

    public ItemTreatmentModelData data() {
        return this.data;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @NotNull
    @Override
    public Set<Disease> curedDiseases() {
        return this.curedDiseases;
    }

    @NotNull
    @Override
    public Collection<SideEffectData> sideEffects() {
        return this.data.sideEffects();
    }

    @NotNull
    public ItemStack itemStack() {
        return CustomStack.getInstance(this.data.itemsadderId()).getItemStack();
    }

    @NotNull
    @Override
    public Component displayName() {
        return this.data.name();
    }
}
