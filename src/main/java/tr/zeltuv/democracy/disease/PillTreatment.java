package tr.zeltuv.democracy.disease;

import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.model.PillTreatmentData;

import javax.annotation.Nonnull;
import java.util.Set;

public class PillTreatment implements Treatment {

    private final PillTreatmentData data;
    private final Set<String> curedDiseases;

    public PillTreatment(@Nonnull PillTreatmentData data) {
        this.data = data;
        this.curedDiseases = Set.copyOf(this.data.curedDiseases());
    }

    public PillTreatmentData data() {
        return this.data;
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @NotNull
    @Override
    public Set<String> curedDiseases() {
        return this.curedDiseases;
    }

    @NotNull
    @Override
    public ItemStack itemStack() {
        return CustomStack.getInstance(this.data.itemsadderId()).getItemStack();
    }
}
