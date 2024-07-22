package tr.zeltuv.democracy.temperature;

import tr.zeltuv.democracy.temperature.impl.ArmorModifier;
import tr.zeltuv.democracy.temperature.impl.BiomeModifier;
import tr.zeltuv.democracy.temperature.impl.CampfireModifier;
import tr.zeltuv.democracy.temperature.impl.LavaModifier;
import tr.zeltuv.democracy.temperature.impl.NetherModifier;
import tr.zeltuv.democracy.temperature.impl.NightModifier;
import tr.zeltuv.democracy.temperature.impl.RainModifier;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TemperatureModifiers {

    private static final List<TempModifier> MODIFIERS = new ArrayList<>();

    public static final BiomeModifier BIOME_MODIFIER = registerModifier(new BiomeModifier());
    public static final CampfireModifier CAMPFIRE_MODIFIER = registerModifier(new CampfireModifier());
    public static final LavaModifier LAVA_MODIFIER = registerModifier(new LavaModifier());
    public static final NightModifier NIGHT_MODIFIER = registerModifier(new NightModifier());
    public static final RainModifier RAIN_MODIFIER = registerModifier(new RainModifier());
    public static final ArmorModifier ARMOR_MODIFIER = registerModifier(new ArmorModifier());
    public static final NetherModifier NETHER_MODIFIER = registerModifier(new NetherModifier());

    private TemperatureModifiers() {

    }

    @Nonnull
    public static List<TempModifier> modifiers() {
        return Collections.unmodifiableList(MODIFIERS);
    }

    @Nonnull
    private static <T extends TempModifier> T registerModifier(@Nonnull T modifier) {
        MODIFIERS.add(modifier);
        return modifier;
    }

}
