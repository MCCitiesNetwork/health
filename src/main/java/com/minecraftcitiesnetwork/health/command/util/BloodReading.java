package com.minecraftcitiesnetwork.health.command.util;

import com.minecraftcitiesnetwork.health.bloodstream.Bloodstream;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;

/** The amount of one treatment in a player's blood. */
public record BloodReading(@NotNull String treatmentId, int amount) {

    /** Every treatment in the player's blood, ordered by id. */
    @NotNull
    public static Collection<BloodReading> of(@NotNull OnlinePlayer player) {
        return player.getPlayerData().bloodstream().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new BloodReading(entry.getKey(), entry.getValue()))
                .toList();
    }

    @NotNull
    public static MessageProvider<BloodReading> line(@NotNull GameModelRegistry<Treatment> treatments,
                                                     @NotNull PluginConfiguration configuration) {
        return (messageContainer, reading) -> reading.build(messageContainer, treatments, configuration);
    }

    @NotNull
    private Component build(@NotNull MessageContainer messageContainer,
                            @NotNull GameModelRegistry<Treatment> treatments,
                            @NotNull PluginConfiguration configuration) {
        Component name = treatments.getFor(this.treatmentId).map(Treatment::displayName)
                .orElseGet(() -> Component.text(this.treatmentId));
        double displayed = Bloodstream.displayValue(this.amount,
                configuration.root().disease().bloodTestDisplayDivisor());
        return messageContainer.template("messages.player-bloodtest.element",
                CommandUtil.bulletTag(messageContainer),
                Placeholder.component("name", name),
                Placeholder.unparsed("internal", Integer.toString(this.amount)),
                Placeholder.unparsed("blood", Bloodstream.formatDisplayValue(displayed)));
    }
}
