/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseData;
import tr.zeltuv.democracy.disease.model.TransmissionData;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaData;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.model.SoundData;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;
import tr.zeltuv.democracy.utils.TaskContainer;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Disease implements Identifiable {

    private final DiseaseData data;
    private final List<InfectionCriteria> infectionCriteria;
    private final List<Symptom> symptoms;
    private final List<Action> actions;
    private final List<SoundData> sounds;

    public Disease(@Nonnull GameModelRegistry<Symptom> symptomsRegistry, @Nonnull DiseaseData data) {
        this.data = data;
        this.infectionCriteria = this.data.infectionData().infectionCriterion().stream()
                .map(InfectionCriteriaData::createCriteria)
                .toList();
        this.symptoms = this.data.symptoms().stream()
                .map(symptomsRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        this.actions = flattenActions(this.symptoms);
        this.sounds = flattenSounds(this.symptoms);
    }

    @Nonnull
    private static List<Action> flattenActions(@Nonnull List<Symptom> symptoms) {
        List<Action> list = new ArrayList<>();
        for (Symptom symptom : symptoms) {
            list.addAll(symptom.data().actions());
        }
        return list;
    }

    @Nonnull
    private static List<SoundData> flattenSounds(@Nonnull List<Symptom> symptoms) {
        List<SoundData> list = new ArrayList<>();
        for (Symptom symptom : symptoms) {
            list.addAll(symptom.data().sounds());
        }
        return list;
    }


    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    public boolean canInfect(@Nonnull OnlinePlayer subject){
        for (InfectionCriteria criteria : this.infectionCriteria) {
            if (!criteria.canInfect(subject)) {
                return false;
            }
        }
        return true;
    }

    public @Nonnull List<InfectionCriteria> infectionCriteria() {
        return this.infectionCriteria;
    }

    public void tryTransmissionInfection(@Nonnull DiseaseManager diseaseManager, @Nonnull OnlinePlayer player) {
        if (diseaseManager.isDisabledRegion(player.getPlayer().getLocation())
                || player.getPlayer().hasPermission(Configuration.CONFIGURATION.getString("exempt-perm"))
                || player.isInfected(this)
        ) {
            return;
        }

        if (rollTransmission()) {
            player.addDisease(this);
        }
    }

    public void applyEffects(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        player.sendMessage(this.data.infectionMessage());
        TaskContainer taskContainer = onlinePlayer.getTaskContainer(this);
        for (Action action : getActionList()) {
            taskContainer.scheduleTask(() -> action.apply(player), action.getInterval());
        }
        for (SoundData sound : getSickSounds()) {
            int interval = sound.intervalTicks();
            World world = player.getWorld();
            taskContainer.scheduleTask(() -> world.playSound(player.getLocation(), sound.sound(), sound.yaw(), sound.pitch()), interval);
        }
    }

    public void removeEffects(@Nonnull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        onlinePlayer.shutdownTasks(this);
        for (Action action : getActionList()) {
            action.remove(player);
        }
    }

    public double getTransmissionChance() {
        TransmissionData transmissionChance = this.data.transmissionData();
        if (transmissionChance == null) {
            return 0D;
        }
        return transmissionChance.infectionRatePercent() / 100D;
    }

    public boolean rollTransmission() {
        return Utils.shouldRollPercent(getTransmissionChance());
    }

    public double getInfectionChance() {
        return this.data.infectionData().infectionChancePercent();
    }

    public String getId() {
        return this.data.id();
    }

    public DiseaseData data() {
        return this.data;
    }

    public Component getDisplayName() {
        return this.data.name();
    }

    public Component getDescription() {
        return this.data.description();
    }

    public Component getSymptomsMessage() {
        return this.data.symptomsMessage();
    }

    public boolean isContagious() {
        return this.data.transmissionData() != null;
    }

    @Nonnull
    public List<SoundData> getSickSounds() {
        return this.sounds;
    }

    @Nonnull
    public List<Action> getActionList() {
        return this.actions;
    }
}

