package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;
import com.minecraftcitiesnetwork.health.utils.Utils;

import java.util.StringJoiner;

public class BiomeInfectionCriteria implements InfectionCriteria {

    private final BiomeData data;
    private final String biomeListText;

    public BiomeInfectionCriteria(@NotNull BiomeData data) {
        this.data = data;
        StringJoiner stringJoiner = new StringJoiner(", ");
        for (Biome biome : data.allowedBiomes()) {
            stringJoiner.add(Utils.readableName(biome.getKey().getKey()));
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
    public Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return messageContainer.template("infection-method-info.biome", Placeholder.unparsed("list", this.biomeListText));
    }
}
