package com.minecraftcitiesnetwork.health.disease.model.action;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class VomitAction extends Action {

    private final List<Material> items;
    private final int count;
    private final int despawnTicks;

    public VomitAction(int interval, @NotNull List<Material> items, int count, int despawnTicks) {
        super(ActionType.VOMIT, interval);
        this.items = List.copyOf(items);
        this.count = count;
        this.despawnTicks = despawnTicks;
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        Player player = onlinePlayer.getPlayer();
        for (int i = 0; i < this.count; i++) {
            Bukkit.getScheduler().runTaskLater(onlinePlayer.getPlugin(), () -> dropItem(player), i);
        }
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
    }

    private void dropItem(Player player) {
        if (!player.isOnline() || !player.isValid()) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Material material = this.items.get(random.nextInt(this.items.size()));

        Location loc = player.getEyeLocation();
        loc.setPitch(loc.getPitch() - 10 + random.nextInt(20));
        loc.setYaw(loc.getYaw() - 10 + random.nextInt(20));
        Vector direction = loc.getDirection().multiply(0.5);
        loc.add(direction);

        Item item = player.getWorld().dropItem(loc, new ItemStack(material));
        item.setVelocity(direction);
        item.setPickupDelay(32767);
        item.setPersistent(false);

        int despawnRate = 6000;
        if (this.despawnTicks < despawnRate) {
            item.setTicksLived(despawnRate - this.despawnTicks);
        }
    }

    @NotNull
    public List<Material> getItems() {
        return this.items;
    }

    public int getCount() {
        return this.count;
    }

    public int getDespawnTicks() {
        return this.despawnTicks;
    }
}
