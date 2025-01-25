package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.disease.model.infection.BiomeData;
import tr.zeltuv.democracy.utils.Utils;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.StringJoiner;

public class BiomeInfectionCriteria implements InfectionCriteria {

    private final BiomeData data;
    private final TextReplacementConfig replacements;

    public BiomeInfectionCriteria(@Nonnull BiomeData data) {
        this.data = data;
        this.replacements = replacementsFor(data);
    }

    private static TextReplacementConfig replacementsFor(@Nonnull BiomeData data) {
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (Biome biome : data.allowedBiomes()) {
            String biomeName = biome.name().replace("_", " ").toLowerCase(Locale.ENGLISH);
            stringJoiner.add(Utils.toTitleCase(biomeName));
        }
        return TextReplacementConfig.builder()
                .matchLiteral("%list%")
                .replacement(stringJoiner.toString())
                .build();
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Player player = subject.getPlayer();
        Location location = player.getLocation();
        World world = location.getWorld();
        Biome biome = world.getBiome(location);
        return this.data.allowedBiomes().contains(biome);
    }

    @NotNull
    @Override
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.messageFor("biome-method-info").replaceText(this.replacements);
    }
}
