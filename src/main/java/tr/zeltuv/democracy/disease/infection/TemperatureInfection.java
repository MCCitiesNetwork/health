/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.disease.infection;

import java.util.List;
import java.util.Map;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.utils.SoundWrapper;

public class TemperatureInfection
extends Disease {
    private double temp;
    private InfectionType.Operator operator;

    public TemperatureInfection(String id, double infectionChance, String displayName, String description, InfectionType infectionType, String infectionMethod, String symptomsMessage, boolean contagious, double contagiousChance, String infectionMessage, String cureMessage, Map<SoundWrapper, Integer> sickSounds, List<Action> actionList, InfectionType.Operator operator, int temp) {
        super(id, infectionChance, displayName, description, infectionType, infectionMethod, symptomsMessage, contagious, contagiousChance, infectionMessage, cureMessage, sickSounds, actionList);
        this.temp = temp;
        this.operator = operator;
    }

    public boolean canBeInfected(OnlinePlayer onlinePlayer) {
        double playerTemp = onlinePlayer.getTemperature();
        return this.operator == InfectionType.Operator.MORE && playerTemp >= this.temp || this.operator == InfectionType.Operator.LESS && playerTemp <= this.temp;
    }

    public double getTemp() {
        return this.temp;
    }

    public InfectionType.Operator getOperator() {
        return this.operator;
    }
}

