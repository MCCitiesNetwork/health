/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.cache;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class PlayerData {
    private UUID uuid;
    private Set<String> diseases;

    public PlayerData(UUID uuid, Collection<String> diseases) {
        this.uuid = uuid;
        this.diseases = new HashSet<>(diseases);
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public Set<String> getDiseases() {
        return Set.copyOf(this.diseases);
    }

    public void addDisease(@Nonnull String disease) {
        this.diseases.add(disease);
    }

    public void removeDisease(@Nonnull String disease) {
        this.diseases.remove(disease);
    }


}

