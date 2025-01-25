package tr.zeltuv.democracy.temperature;

import tr.zeltuv.democracy.player.OnlinePlayer;

public abstract class TempModifier {
    private String typeId;

    public TempModifier(String typeId) {
        this.typeId = typeId;
    }

    public abstract double getValue(OnlinePlayer onlinePlayer);

    public String getTypeId() {
        return this.typeId;
    }
}

