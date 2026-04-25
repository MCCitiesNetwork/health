package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;
import com.minecraftcitiesnetwork.health.utils.Utils;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.StringJoiner;

public class BiomeInfectionCriteria implements InfectionCriteria {

    private final BiomeData data;
    private final String biomeListText;

    public BiomeInfectionCriteria(@Nonnull BiomeData data) {
        this.data = data;
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (Biome biome : data.allowedBiomes()) {
            NamespacedKey key = biome.getKey();
            String path = key.getKey().replace("_", " ").toLowerCase(Locale.ENGLISH);
            stringJoiner.add(Utils.toTitleCase(path));
        }
        this.biomeListText = stringJoiner.toString();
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
        return messageContainer.template("infection-method-info.biome", Placeholder.unparsed("list", this.biomeListText));
    }
}
