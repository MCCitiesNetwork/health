/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.util.io.BukkitObjectInputStream
 *  org.bukkit.util.io.BukkitObjectOutputStream
 */
package tr.zeltuv.democracy.utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import tr.zeltuv.democracy.DiseasePlugin;

public class ItemSerializer {
    public static String serializeIntoString(Map<Integer, ItemStack> slotItemList) {
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream bukkitObjectOutputStream = new BukkitObjectOutputStream(byteArrayOutputStream);
            bukkitObjectOutputStream.writeObject(slotItemList);
            bukkitObjectOutputStream.flush();
            String s = Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
            bukkitObjectOutputStream.close();
            byteArrayOutputStream.close();
            return s;
        }
        catch (IOException e) {
            e.printStackTrace();
            DiseasePlugin.log("Data corruption error !");
            return null;
        }
    }

    public static Map<Integer, ItemStack> fromMapString(String data) {
        try {
            ByteArrayInputStream arrayInputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream objectInputStream = new BukkitObjectInputStream(arrayInputStream);
            Map<Integer, ItemStack> itemStacks = (Map<Integer, ItemStack>)objectInputStream.readObject();
            objectInputStream.close();
            arrayInputStream.close();
            return itemStacks;
        }
        catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    public static String serializeIntoString(ItemStack itemStack) {
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream bukkitObjectOutputStream = new BukkitObjectOutputStream(byteArrayOutputStream);
            bukkitObjectOutputStream.writeObject(itemStack);
            bukkitObjectOutputStream.flush();
            String s = Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray());
            bukkitObjectOutputStream.close();
            byteArrayOutputStream.close();
            return s;
        }
        catch (IOException e) {
            e.printStackTrace();
            DiseasePlugin.log("Data corruption error !");
            return null;
        }
    }

    public static ItemStack fromString(String data) {
        try {
            ByteArrayInputStream arrayInputStream = new ByteArrayInputStream(Base64.getDecoder().decode(data));
            BukkitObjectInputStream objectInputStream = new BukkitObjectInputStream(arrayInputStream);
            ItemStack itemStack = (ItemStack)objectInputStream.readObject();
            objectInputStream.close();
            arrayInputStream.close();
            return itemStack;
        }
        catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}

