package tr.zeltuv.democracy.manager.impl;

import tr.zeltuv.democracy.disease.Treatment;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class TreatmentRegistry {

    private final Map<String, Treatment> treatments = new HashMap<>();

    @Nonnull
    public Optional<Treatment> getTreatment(@Nonnull String id) {
        return Optional.ofNullable(this.treatments.get(id));
    }

    public boolean isTreatment(@Nonnull String id) {
        return this.treatments.containsKey(id);
    }

    @Nonnull
    public Set<String> treatmentIds() {
        return Collections.unmodifiableSet(this.treatments.keySet());
    }

    @Nonnull
    public Collection<Treatment> treatments() {
        return Collections.unmodifiableCollection(this.treatments.values());
    }

}
