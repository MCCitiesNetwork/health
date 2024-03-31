/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package tr.zeltuv.democracy.disease.infection;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bukkit.Material;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.utils.SoundWrapper;

public class ConsumeInfection extends Disease {
    private Set<Material> material;

    public ConsumeInfection(String id, double infectionChance, String displayName, String description, InfectionType infectionType, String infectionMethod, String symptomsMessage, boolean contagious, double contagiousChance, String infectionMessage, String cureMessage, Map<SoundWrapper, Integer> sickSounds, List<Action> actionList, Collection<Material> material) {
        super(id, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sickSounds, actionList);
        this.material = EnumSet.copyOf(material);
    }

    public Collection<Material> getMaterials() {
        return Set.copyOf(this.material);
    }
}

