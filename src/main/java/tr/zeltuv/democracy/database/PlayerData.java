/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final Set<String> diseases;
    private final Map<String, VaccineRecord> vaccines;

    public PlayerData(@Nonnull UUID uuid) {
        this(uuid, Collections.emptySet(), Collections.emptySet());
    }

    public PlayerData(@Nonnull UUID uuid,
                      @Nonnull Collection<String> diseases,
                      @Nonnull Collection<VaccineRecord> vaccines) {
        this.uuid = uuid;
        this.diseases = new HashSet<>(diseases);
        this.vaccines = HashMap.newHashMap(vaccines.size());
        for (VaccineRecord vaccineRecord : vaccines) {
            this.vaccines.put(vaccineRecord.vaccineId(), vaccineRecord);
        }
    }

    public PlayerData(@Nonnull PlayerData other) {
        this.uuid = other.uuid();
        this.diseases = new HashSet<>(other.diseases);
        this.vaccines = new HashMap<>(other.vaccines);
    }

    @Nonnull
    public UUID uuid() {
        return this.uuid;
    }

    @Nonnull
    public Set<String> diseases() {
        return Set.copyOf(this.diseases);
    }

    @Nonnull
    public Map<String, VaccineRecord> vaccines() {
        return Map.copyOf(this.vaccines);
    }

    public void addDisease(@Nonnull String disease) {
        this.diseases.add(disease);
    }

    public void removeDisease(@Nonnull String disease) {
        this.diseases.remove(disease);
    }

    public void clearDiseases() {
        this.diseases.clear();
    }

    public void addVaccine(@Nonnull VaccineRecord vaccine) {
        this.vaccines.put(vaccine.vaccineId(), vaccine);
    }

    public void removeVaccine(@Nonnull String vaccine) {
        this.vaccines.remove(vaccine);
    }

    public void clearVaccines() {
        this.vaccines.clear();
    }


}

