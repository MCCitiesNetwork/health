/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseData;
import tr.zeltuv.democracy.disease.model.TransmissionData;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaData;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Utils;
import tr.zeltuv.democracy.utils.model.SoundData;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Disease implements Identifiable {

    private final UserManager userManager;

    private final DiseaseData data;
    private final List<InfectionCriteria> infectionCriteria;
    private final List<Symptom> symptoms;
    private final List<Action> actions;
    private final List<SoundData> sounds;

    public Disease(@Nonnull UserManager userManager,
                   @Nonnull GameModelRegistry<Symptom> symptomsRegistry,
                   @Nonnull DiseaseData data) {
        this.userManager = userManager;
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

    public void cure(OnlinePlayer player, boolean save) {
        player.getPlayer().sendMessage(this.data.cureMessage());
        player.removeDisease(this);
        for (Action action : getActionList()) {
            action.remove(player.getPlayer());
        }
        if (save) {
           this.userManager.savePlayer(player.getPlayer());
        }
    }

    public void cure(OnlinePlayer player) {
        cure(player, true);
    }

    public void rollInfectionSpread(@Nonnull DiseaseManager diseaseManager, @Nonnull OnlinePlayer player) {
        if (diseaseManager.getDisabledWorlds().contains(player.getPlayer().getWorld().getName())) {
            return;
        }

        if (diseaseManager.isDisabledRegion(player.getPlayer().getLocation())) {
            return;
        }
        if (player.getDiseases().containsKey(this.getId())) {
            return;
        }
        if (player.getPlayer().hasPermission(Configuration.CONFIGURATION.getString("exempt-perm"))) {
            return;
        }
        if (rollSpread()) {
            infect(player);
        }
    }

    public boolean infect(OnlinePlayer player) {
        return infect(player, true);
    }

    public boolean infect(OnlinePlayer player, boolean save) {
        if (player.getDiseases().containsKey(this.getId())) {
            return false;
        }
        player.getPlayer().sendMessage(this.data.infectionMessage());
        player.getDiseases().put(this.data.id(), this);
        for (Action action : getActionList()) {
            if (action.getInterval() != -1) continue;
            action.apply(player.getPlayer());
        }
        player.getPlayerData().addDisease(this.data.id());
        if (save) {
            this.userManager.savePlayer(player.getPlayer());
        }
        return true;
    }

    public void tick(OnlinePlayer player, int i) {
        for (Action action : getActionList()) {
            if (action.getInterval() == -1 || i % action.getInterval() != 0) continue;
            action.apply(player.getPlayer());
        }
    }

    public double getSpreadChance() {
        TransmissionData spreadData = this.data.transmissionData();
        if (spreadData == null) {
            return 0;
        }
        return spreadData.infectionRatePercent();
    }

    public boolean rollSpread() {
        return Utils.shouldRollPercent(getSpreadChance());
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

