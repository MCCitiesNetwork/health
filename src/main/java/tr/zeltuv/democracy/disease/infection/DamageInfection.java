/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package tr.zeltuv.democracy.disease.infection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.event.entity.EntityDamageEvent;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.utils.SoundWrapper;

public class DamageInfection
extends Disease {
    Map<EntityDamageEvent.DamageCause, Double> damages = new HashMap<EntityDamageEvent.DamageCause, Double>();

    public DamageInfection(String id, double infectionChance, String displayName, String description, InfectionType infectionType, String infectionMethod, String symptomsMessage, boolean contagious, double contagiousChance, String infectionMessage, String cureMessage, Map<SoundWrapper, Integer> sickSounds, List<Action> actionList, Map<EntityDamageEvent.DamageCause, Double> damages) {
        super(id, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sickSounds, actionList);
        this.damages = damages;
    }

    public Map<EntityDamageEvent.DamageCause, Double> getDamages() {
        return this.damages;
    }
}

