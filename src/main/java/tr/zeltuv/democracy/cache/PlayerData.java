/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.cache;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerData {
    private UUID uuid;
    private List<String> diseases = new ArrayList<String>();

    public PlayerData(UUID uuid, List<String> diseases) {
        this.uuid = uuid;
        this.diseases = diseases;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public List<String> getDiseases() {
        return this.diseases;
    }
}

