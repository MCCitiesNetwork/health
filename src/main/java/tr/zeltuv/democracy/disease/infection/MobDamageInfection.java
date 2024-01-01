/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.EntityType
 */
package tr.zeltuv.democracy.disease.infection;

import java.util.List;
import java.util.Map;
import org.bukkit.entity.EntityType;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.utils.SoundWrapper;

public class MobDamageInfection
extends Disease {
    private EntityType entityType;
    private double damage;

    public MobDamageInfection(String id, double infectionChance, String displayName, String description, InfectionType infectionType, String infectionMethod, String symptomsMessage, boolean contagious, double contagiousChance, String infectionMessage, String cureMessage, Map<SoundWrapper, Integer> sickSounds, List<Action> actionList, EntityType entityType, double damage) {
        super(id, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sickSounds, actionList);
        this.entityType = entityType;
        this.damage = damage;
    }

    public double getDamage() {
        return this.damage;
    }

    public EntityType getEntityType() {
        return this.entityType;
    }
}

