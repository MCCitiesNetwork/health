/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Material
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.inventory.ItemFlag
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.inventory.meta.LeatherArmorMeta
 *  org.bukkit.inventory.meta.SkullMeta
 */
package tr.zeltuv.democracy.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;

public class ItemBuilder
extends ItemStack {
    public ItemBuilder(Material mat) {
        super(mat);
    }

    public ItemBuilder(Material material, short data) {
        super(material, 1, data);
    }

    public ItemBuilder(ItemStack is) {
        super(is);
    }

    public ItemBuilder amount(int amount) {
        this.setAmount(amount);
        return this;
    }

    public ItemBuilder skullOwner(String owner) {
        SkullMeta skullMeta = (SkullMeta)this.getItemMeta();
        skullMeta.setOwner(owner);
        this.setItemMeta((ItemMeta)skullMeta);
        return this;
    }

    public ItemBuilder flag(ItemFlag ... itemFlag) {
        ItemMeta itemMeta = this.getItemMeta();
        itemMeta.addItemFlags(itemFlag);
        this.setItemMeta(itemMeta);
        return this;
    }

    public ItemBuilder unbreakeable(boolean b) {
        ItemMeta meta = this.getItemMeta();
        meta.setUnbreakable(b);
        this.setItemMeta(meta);
        return this;
    }

    public ItemBuilder name(String name) {
        ItemMeta meta = this.getItemMeta();
        meta.setDisplayName(name);
        this.setItemMeta(meta);
        return this;
    }

    public ItemBuilder lore(String ... text) {
        ItemMeta meta = this.getItemMeta();
        meta.setLore(Arrays.asList((String[])text.clone()));
        this.setItemMeta(meta);
        return this;
    }

    public ItemBuilder lore(List<String> list) {
        ItemMeta meta = this.getItemMeta();
        meta.setLore(list);
        this.setItemMeta(meta);
        return this;
    }

    public ItemBuilder durability(int durability) {
        this.setDurability((short)durability);
        return this;
    }

    public ItemBuilder enchantment(Enchantment enchantment, int level) {
        this.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    public ItemBuilder enchantment(Enchantment enchantment) {
        ItemMeta itM = this.getItemMeta();
        itM.addEnchant(enchantment, 1, true);
        this.setItemMeta(itM);
        return this;
    }

    public ItemBuilder type(Material material) {
        this.setType(material);
        return this;
    }

    public ItemBuilder clearLore() {
        ItemMeta meta = this.getItemMeta();
        meta.setLore(new ArrayList());
        this.setItemMeta(meta);
        return this;
    }

    public ItemBuilder clearEnchantments() {
        this.getEnchantments().keySet().forEach(arg_0 -> ((ItemBuilder)this).removeEnchantment(arg_0));
        return this;
    }

    public ItemBuilder color(Color color) {
        if (this.getType() == Material.LEATHER_BOOTS || this.getType() == Material.LEATHER_CHESTPLATE || this.getType() == Material.LEATHER_HELMET || this.getType() == Material.LEATHER_LEGGINGS) {
            LeatherArmorMeta meta = (LeatherArmorMeta)this.getItemMeta();
            meta.setColor(color);
            this.setItemMeta((ItemMeta)meta);
            return this;
        }
        throw new IllegalArgumentException("color() only applicable for leather armor!");
    }
}

