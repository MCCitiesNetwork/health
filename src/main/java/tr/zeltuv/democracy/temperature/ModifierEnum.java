/*
 * Decompiled with CFR 0.152.
 */
package tr.zeltuv.democracy.temperature;

import tr.zeltuv.democracy.temperature.TempModifier;
import tr.zeltuv.democracy.temperature.impl.ArmorModifier;
import tr.zeltuv.democracy.temperature.impl.BiomeModifier;
import tr.zeltuv.democracy.temperature.impl.CampfireModifier;
import tr.zeltuv.democracy.temperature.impl.LavaModifier;
import tr.zeltuv.democracy.temperature.impl.NetherModifier;
import tr.zeltuv.democracy.temperature.impl.NightModifier;
import tr.zeltuv.democracy.temperature.impl.RainModifier;

public enum ModifierEnum {
    HOT_BIOME(new NetherModifier()),
    BIOME(new BiomeModifier()),
    CAMPFIRE(new CampfireModifier()),
    LAVA(new LavaModifier()),
    NIGHT(new NightModifier()),
    RAIN(new RainModifier()),
    ARMOR(new ArmorModifier());

    private TempModifier modifier;

    private ModifierEnum(TempModifier modifier) {
        this.modifier = modifier;
    }

    public TempModifier getModifier() {
        return this.modifier;
    }
}

