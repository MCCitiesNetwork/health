/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.Recipe
 *  org.bukkit.inventory.ShapedRecipe
 *  tr.zeltuv.democracy.loader.nbtapi.changeme.nbtapi.NBTItem
 */
package tr.zeltuv.democracy.disease.craft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.tr7zw.changeme.nbtapi.NBTItem;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;

public class Cure {
    private String id;
    private List<String> curedDiseases = new ArrayList<>();
    Map<Character, Material> ingredients = new HashMap<>();
    private String[] pattern;
    private Material itemMaterial;
    private String itemDisplayName;
    private List<String> itemLore;
    private ShapedRecipe shapedRecipe;

    public Cure(String id, List<String> curedDiseases, Map<Character, Material> ingredients, String[] pattern, Material itemMaterial, String itemDisplayName, List<String> itemLore) {
        this.id = id;
        this.curedDiseases = curedDiseases;
        this.ingredients = ingredients;
        this.pattern = pattern;
        this.itemMaterial = itemMaterial;
        this.itemDisplayName = itemDisplayName;
        this.itemLore = itemLore;
    }

    public void load() {
        Bukkit.addRecipe(this.getShapedRecipe());
    }

    public ShapedRecipe getShapedRecipe() {
        if (this.shapedRecipe == null) {
            if (Bukkit.getRecipe(NamespacedKey.minecraft(this.id)) != null) {
                Bukkit.removeRecipe(NamespacedKey.minecraft(this.id));
            }
            this.shapedRecipe = new ShapedRecipe(NamespacedKey.minecraft(this.id), this.getItem(1));
            this.shapedRecipe.shape(this.pattern);
            this.ingredients.forEach((character, material) -> this.shapedRecipe.setIngredient(character, material));
        }
        return this.shapedRecipe;
    }

    public String getId() {
        return this.id;
    }

    public List<String> getCuredDiseases() {
        return this.curedDiseases;
    }

    public ItemStack getItem(int amount) {

        ItemStack itemStack = new ItemStack(this.itemMaterial);
        itemStack.setAmount(amount);
        ItemMeta meta = itemStack.getItemMeta();
        meta.setDisplayName(this.itemDisplayName);
        meta.setLore(this.itemLore);
        itemStack.setItemMeta(meta);

        NBTItem nbtItem = new NBTItem(itemStack);
        nbtItem.setString("cureId", this.id);
        return nbtItem.getItem();
    }

    public Map<Character, Material> getIngredients() {
        return this.ingredients;
    }

    public String[] getPattern() {
        return this.pattern;
    }
}

