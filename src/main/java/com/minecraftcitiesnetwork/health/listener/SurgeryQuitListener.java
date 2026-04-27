package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import com.minecraftcitiesnetwork.health.surgery.SurgeryService;
import com.minecraftcitiesnetwork.health.surgery.SurgerySession;

import javax.annotation.Nonnull;
import java.util.UUID;

public class SurgeryQuitListener implements Listener {

    private final SurgeryService surgeryService;

    public SurgeryQuitListener(@Nonnull SurgeryService surgeryService) {
        this.surgeryService = surgeryService;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        SurgerySession session = this.surgeryService.sessionManager().byPatient(uuid);
        if (session == null) {
            session = this.surgeryService.sessionManager().bySurgeon(uuid);
        }
        if (session != null) {
            this.surgeryService.cancelQuietly(session);
        }
    }
}
