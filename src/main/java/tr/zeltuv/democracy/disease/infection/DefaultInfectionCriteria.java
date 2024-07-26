package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaType;
import tr.zeltuv.democracy.utils.Keys;

import javax.annotation.Nonnull;

public enum DefaultInfectionCriteria implements InfectionCriteriaType {

    BIOME("biome"),
    CONSUMPTION("consumption"),
    DAMAGE("damage"),
    ENTITY_PROXIMITY("entity-proximity"),
    MOB_DAMAGE("mob-damage"),
    TEMPERATURE("temperature"),
    BAD_TREATMENT("bad-treatment");

    private final Key key;

    DefaultInfectionCriteria(@Nonnull @KeyPattern.Value String value) {
        this.key = Keys.create(value);
    }

    @Nonnull
    @Override
    public Key key() {
        return this.key;
    }
}
