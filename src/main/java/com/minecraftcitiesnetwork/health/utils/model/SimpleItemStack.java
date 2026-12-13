package com.minecraftcitiesnetwork.health.utils.model;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@ConfigSerializable
public record SimpleItemStack(
        @Setting @Required @NotNull Material material,
        @Setting @Nullable Component displayName,
        @Setting @Nullable List<Component> lore
) {

    public SimpleItemStack(@NotNull Material material,
                           @Nullable Component displayName,
                           @Nullable List<Component> lore) {
        this.material = material;
        this.displayName = displayName;
        if (lore != null) {
            this.lore = List.copyOf(lore);
        } else {
            this.lore = null;
        }
    }

    @NotNull
    public static SimpleItemStack fromItemStack(@NotNull ItemStack itemStack) {
        return new SimpleItemStack(itemStack.getType(), itemStack.getItemMeta().displayName(), itemStack.lore());
    }

    @NotNull
    public ItemStack asItemStack() {
        ItemStack itemStack = new ItemStack(this.material);
        ItemMeta meta = itemStack.getItemMeta();
        if (this.displayName != null) {
            meta.displayName(this.displayName);
        }
        if (this.lore != null) {
            meta.lore(this.lore);
        }
        itemStack.setItemMeta(meta);
        return itemStack;
    }

}
