package com.minecraftcitiesnetwork.health.disease.model.action;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import com.minecraftcitiesnetwork.health.disease.SymptomHolder;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class GlowAction extends Action {

    // Team names are prefixed to avoid collisions with other plugins.
    private static final String TEAM_PREFIX = "_h_glow_";

    private static final TypedKey<List<GlowAction>> KEY_ACTIVE_GLOWS =
            new TypedKey<>(Keys.create("glow-active"));

    private final NamedTextColor colour;
    private final int priority;

    public GlowAction(int interval, @NotNull NamedTextColor colour, int priority) {
        super(interval);
        this.colour = colour;
        this.priority = priority;
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        Player player = onlinePlayer.getPlayer();
        List<GlowAction> active = onlinePlayer.keyValueStore().getOrCreate(KEY_ACTIVE_GLOWS, ArrayList::new);
        if (!active.contains(this)) {
            active.add(this);
        }
        applyHighestPriority(player, active);
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        List<GlowAction> active = onlinePlayer.keyValueStore().getOrCreate(KEY_ACTIVE_GLOWS, ArrayList::new);
        active.remove(this);
        if (active.isEmpty()) {
            if (player.isGlowing()) {
                player.setGlowing(false);
            }
            leaveTeam(player);
        } else {
            applyHighestPriority(player, active);
        }
    }

    public static Optional<NamedTextColor> activeColour(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        if (!player.isGlowing()) {
            return Optional.empty();
        }
        return glowTeam(player)
                .map(team -> NamedTextColor.NAMES.value(team.getName().substring(TEAM_PREFIX.length())));
    }

    /** The team colouring the player's glow, if Health put them in one. */
    @NotNull
    private static Optional<Team> glowTeam(@NotNull Player player) {
        return Optional.ofNullable(Bukkit.getScoreboardManager().getMainScoreboard().getEntryTeam(player.getName()))
                .filter(team -> team.getName().startsWith(TEAM_PREFIX));
    }

    private static void leaveTeam(@NotNull Player player) {
        glowTeam(player).ifPresent(team -> {
            team.removeEntry(player.getName());
            if (team.getEntries().isEmpty()) {
                team.unregister();
            }
        });
    }

    private static void applyHighestPriority(Player player, List<GlowAction> active) {
        GlowAction winner = active.stream()
                .max(Comparator.comparingInt(action -> action.priority))
                .orElseThrow();
        if (!player.isGlowing()) {
            player.setGlowing(true);
        }
        Team targetTeam = getOrCreateTeam(winner.colour);
        if (!targetTeam.hasEntry(player.getName())) {
            leaveTeam(player);
            targetTeam.addEntry(player.getName());
        }
    }

    @NotNull
    private static Team getOrCreateTeam(@NotNull NamedTextColor colour) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        String name = teamName(colour);
        Team team = scoreboard.getTeam(name);
        if (team == null) {
            team = scoreboard.registerNewTeam(name);
            team.color(colour);
        }
        return team;
    }

    @NotNull
    private static String teamName(@NotNull NamedTextColor colour) {
        return TEAM_PREFIX + NamedTextColor.NAMES.key(colour);
    }
}
