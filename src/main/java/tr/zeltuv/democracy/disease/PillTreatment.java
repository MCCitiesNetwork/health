package tr.zeltuv.democracy.disease;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.model.PillTreatmentData;
import tr.zeltuv.democracy.utils.model.RecipeData;

import javax.annotation.Nonnull;
import java.util.Map;

public class PillTreatment implements Treatment {

    private final PillTreatmentData data;

    public PillTreatment(@Nonnull PillTreatmentData data) {
        this.data = data;
    }

    public PillTreatmentData data() {
        return this.data;
    }

    public void registerRecipe(@Nonnull Plugin plugin, @Nonnull Server server) {
        RecipeData recipeData = this.data.recipe();
        NamespacedKey key = new NamespacedKey(plugin, this.data.id());
        ShapedRecipe recipe = new ShapedRecipe(key, new ItemStack(recipeData.result().asItemStack()));
        recipe.shape(recipeData.shape());
        for (Map.Entry<Character, Material> entry : recipeData.characterMap().entrySet()) {
            recipe.setIngredient(entry.getKey(), entry.getValue());
        }
        server.addRecipe(recipe);
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }
}
