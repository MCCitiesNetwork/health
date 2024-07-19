package tr.zeltuv.democracy.disease;

import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import java.util.Set;

public interface Treatment {

    @Nonnull String id();

    @Nonnull
    Set<String> curedDiseases();

    @Nonnull
    ItemStack itemStack();

}
