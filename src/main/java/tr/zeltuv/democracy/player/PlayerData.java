/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.player;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private final Set<String> diseases;

    public PlayerData(@Nonnull UUID uuid) {
        this(uuid, Collections.emptySet());
    }

    public PlayerData(@Nonnull UUID uuid, @Nonnull Collection<String> diseases) {
        this.uuid = uuid;
        this.diseases = new HashSet<>(diseases);
    }

    public PlayerData(@Nonnull PlayerData other) {
        this.uuid = other.uuid();
        this.diseases = new HashSet<>(other.diseases);
    }

    @Nonnull
    public UUID uuid() {
        return this.uuid;
    }

    @Nonnull
    public Set<String> diseases() {
        return Set.copyOf(this.diseases);
    }

    public void addDisease(@Nonnull String disease) {
        this.diseases.add(disease);
    }

    public void removeDisease(@Nonnull String disease) {
        this.diseases.remove(disease);
    }


}

