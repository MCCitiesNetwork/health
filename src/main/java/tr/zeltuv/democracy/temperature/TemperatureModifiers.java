package tr.zeltuv.democracy.temperature;

import org.bukkit.plugin.Plugin;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.temperature.impl.ArmorModifier;
import tr.zeltuv.democracy.temperature.impl.BiomeModifier;
import tr.zeltuv.democracy.temperature.impl.CampfireModifier;
import tr.zeltuv.democracy.temperature.impl.LavaModifier;
import tr.zeltuv.democracy.temperature.impl.NetherModifier;
import tr.zeltuv.democracy.temperature.impl.NightModifier;
import tr.zeltuv.democracy.temperature.impl.RainModifier;

import javax.annotation.Nonnull;
import java.util.Collections;
import java.util.List;

public final class TemperatureModifiers {

    private final List<TempModifier> modifiers;

    public TemperatureModifiers(@Nonnull Plugin plugin, @Nonnull PluginConfiguration configuration) {
        this.modifiers = List.of(
                new BiomeModifier(plugin, configuration),
                new CampfireModifier(configuration),
                new LavaModifier(configuration),
                new NightModifier(configuration),
                new RainModifier(configuration),
                new ArmorModifier(configuration),
                new NetherModifier(configuration)
        );
    }

    @Nonnull
    public List<TempModifier> modifiers() {
        return Collections.unmodifiableList(this.modifiers);
    }
}
