/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.disease;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.utils.SoundWrapper;
import tr.zeltuv.democracy.utils.Utils;

public class Disease {
    private String id;
    private double infectionChance;
    private String displayName;
    private String description;
    private InfectionType infectionType;
    private String infectionMethod;
    private boolean contagious;
    private double contagiousChance;
    private String infectionMessage;
    private String cureMessage;
    private String symptomsMessage;
    private Map<SoundWrapper, Integer> sickSounds = new HashMap<SoundWrapper, Integer>();
    private List<Action> actionList = new ArrayList<Action>();
    private DiseaseManager diseaseManager;

    public Disease(String id, double infectionChance, String displayName, String description, InfectionType infectionType, String infectionMethod, String symptomsMessage, boolean contagious, double contagiousChance, String infectionMessage, String cureMessage, Map<SoundWrapper, Integer> sickSounds, List<Action> actionList) {
        this.diseaseManager = DiseasePlugin.get().diseaseManager;
        this.id = id;
        this.infectionChance = infectionChance;
        this.displayName = displayName;
        this.description = description;
        this.infectionType = infectionType;
        this.infectionMethod = infectionMethod;
        this.contagious = contagious;
        this.contagiousChance = contagiousChance;
        this.infectionMessage = infectionMessage;
        this.cureMessage = cureMessage;
        this.symptomsMessage = symptomsMessage;
        this.sickSounds = sickSounds;
        this.actionList = actionList;
    }

    public void cure(OnlinePlayer player, boolean save) {
        player.getPlayer().sendMessage(this.cureMessage);
        player.getDiseases().remove(this.id);
        for (Action action : this.actionList) {
            action.remove(player.getPlayer());
        }
        player.getPlayerData().getDiseases().remove(this.id);
        if (save) {
            DiseasePlugin.get().getDatabase().save(player.getPlayerData());
        }
    }

    public void cure(OnlinePlayer player) {
        this.cure(player, true);
    }

    public void infectOnChance(OnlinePlayer player) {
        if (this.diseaseManager.getDisabledWorlds().contains(player.getPlayer().getWorld().getName())) {
            return;
        }

        if (this.diseaseManager.isDisabledRegion(player.getPlayer().getLocation())) {
            return;
        }
        if (player.getDiseases().containsKey(this.getId())) {
            return;
        }
        if (player.getPlayer().hasPermission(Configuration.CONFIGURATION.getString("exempt-perm"))) {
            return;
        }
        double randomNumber = Utils.getRandomDouble(0, 99, "#.###");
        if (randomNumber < this.infectionChance) {
            this.infect(player);
        }
    }

    public boolean infect(OnlinePlayer player) {
        return this.infect(player, true);
    }

    public boolean infect(OnlinePlayer player, boolean save) {
        if (player.getDiseases().containsKey(this.getId())) {
            return false;
        }
        player.getPlayer().sendMessage(this.infectionMessage);
        player.getDiseases().put(this.id, this);
        for (Action action : this.actionList) {
            if (action.getInterval() != -1) continue;
            action.apply(player.getPlayer());
        }
        if (!player.getPlayerData().getDiseases().contains(this.id)) {
            player.getPlayerData().getDiseases().add(this.id);
        }
        if (save) {
            DiseasePlugin.get().getDatabase().save(player.getPlayerData());
        }
        return true;
    }

    public void tick(OnlinePlayer player, int i) {
        for (Action action : this.actionList) {
            if (action.getInterval() == -1 || i % action.getInterval() != 0) continue;
            action.apply(player.getPlayer());
        }
    }

    public boolean checkRandomContagious() {
        double randomNumber = Utils.getRandomDouble(0, 99, "#.###");
        return randomNumber < this.contagiousChance;
    }

    public void setInfectionChance(double infectionChance) {
        this.infectionChance = infectionChance;
    }

    public double getInfectionChance() {
        return this.infectionChance;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDescription() {
        return this.description;
    }

    public String getSymptomsMessage() {
        return this.symptomsMessage;
    }

    public void setSymptomsMessage(String symptomsMessage) {
        this.symptomsMessage = symptomsMessage;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public InfectionType getInfectionType() {
        return this.infectionType;
    }

    public void setInfectionType(InfectionType infectionType) {
        this.infectionType = infectionType;
    }

    public String getInfectionMethod() {
        return this.infectionMethod;
    }

    public void setInfectionMethod(String infectionMethod) {
        this.infectionMethod = infectionMethod;
    }

    public boolean isContagious() {
        return this.contagious;
    }

    public void setContagious(boolean contagious) {
        this.contagious = contagious;
    }

    public double getContagiousChance() {
        return this.contagiousChance;
    }

    public void setContagiousChance(double contagiousChance) {
        this.contagiousChance = contagiousChance;
    }

    public String getInfectionMessage() {
        return this.infectionMessage;
    }

    public void setInfectionMessage(String infectionMessage) {
        this.infectionMessage = infectionMessage;
    }

    public Map<SoundWrapper, Integer> getSickSounds() {
        return this.sickSounds;
    }

    public void setSickSounds(Map<SoundWrapper, Integer> sickSounds) {
        this.sickSounds = sickSounds;
    }

    public List<Action> getActionList() {
        return this.actionList;
    }

    public void setActionList(List<Action> actionList) {
        this.actionList = actionList;
    }
}

