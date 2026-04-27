package com.minecraftcitiesnetwork.health.listener;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import com.minecraftcitiesnetwork.health.disease.SurgeryTreatment;
import com.minecraftcitiesnetwork.health.disease.model.SurgeryInterruptionRule;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.surgery.SurgeryService;
import com.minecraftcitiesnetwork.health.surgery.SurgerySession;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.UUID;

/**
 * Detects surgeon/patient drift during an active surgery. Filtered to block-boundary moves to keep
 * the per-tick cost bounded; we only care once a player crosses a whole-block threshold.
 */
public class SurgeryMoveListener implements Listener {

    private final PlayerManager playerManager;
    private final SurgeryService surgeryService;

    public SurgeryMoveListener(@Nonnull PlayerManager playerManager, @Nonnull SurgeryService surgeryService) {
        this.playerManager = playerManager;
        this.surgeryService = surgeryService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        Block fromBlock = event.getFrom().getBlock();
        Block toBlock = to.getBlock();
        if (fromBlock.equals(toBlock)) {
            return;
        }
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        SurgerySession session = this.surgeryService.sessionManager().byPatient(uuid);
        if (session == null) {
            session = this.surgeryService.sessionManager().bySurgeon(uuid);
        }
        if (session == null) {
            return;
        }
        SurgeryTreatment surgery = this.surgeryService.surgeryById(session.procedureId());
        if (surgery == null) {
            return;
        }
        Player surgeon = this.playerManager.getOrCreateOnlinePlayer(session.surgeonUuid()).getPlayer();
        Player patient = this.playerManager.getOrCreateOnlinePlayer(session.patientUuid()).getPlayer();
        double distance;
        if (surgeon == null || patient == null || !surgeon.getWorld().equals(patient.getWorld())) {
            distance = Double.MAX_VALUE;
        } else {
            distance = surgeon.getLocation().distance(patient.getLocation());
        }
        Optional<SurgeryInterruptionRule> rule = this.surgeryService.classifyMovement(surgery, distance);
        // possible bug with the if else-if block?
        if (rule.isPresent()) {
            this.surgeryService.applyInterruption(session, rule.get());
        } else if (distance == Double.MAX_VALUE) {
            this.surgeryService.cancelQuietly(session);
        }
    }
}
