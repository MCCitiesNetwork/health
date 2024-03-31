
package tr.zeltuv.democracy.listener;

import de.tr7zw.changeme.nbtapi.NBT;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;

public class HoldListener
implements Listener {

    public HoldListener(DiseasePlugin diseasePlugin, DiseaseManager diseaseManager) {
    }

    @EventHandler
    public void onItemHold(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack itemStack = player.getInventory().getItem(event.getNewSlot());
        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return;
        }


        if (!NBT.get(itemStack, (readableNBT) -> {
            return readableNBT.hasTag("cureId");
        })) {
            return;
        }
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                new TextComponent(Configuration.getMessage("cure-held-message", true)));
    }
}

