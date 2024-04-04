package tr.zeltuv.democracy.disease.model.infection;

import tr.zeltuv.democracy.disease.infection.InfectionCriteria;

import javax.annotation.Nonnull;

public interface InfectionCriteriaData {

    @Nonnull
    InfectionCriteriaType type();

    @Nonnull
    InfectionCriteria createCriteria();

}
