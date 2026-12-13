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
    // Paper 1.21.4 supports team names longer than the legacy 16-char limit.
    private static final String TEAM_PREFIX = "_h_glow_";

    @SuppressWarnings("unchecked")
    private static final TypedKey<List<GlowEntry>> KEY_ACTIVE_GLOWS =
            new TypedKey<>((Class<List<GlowEntry>>) (Class<?>) List.class,
                    Keys.create("glow-active"));

    private final NamedTextColor colour;
    private final int priority;

    public GlowAction(int interval, @NotNull NamedTextColor colour, int priority) {
        super(ActionType.GLOW, interval);
        this.colour = colour;
        this.priority = priority;
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer, @NotNull SymptomHolder holder) {
        Player player = onlinePlayer.getPlayer();
        List<GlowEntry> entries = onlinePlayer.transientKVStore().getOrCreate(KEY_ACTIVE_GLOWS, ArrayList::new);
        GlowEntry entry = new GlowEntry(this.priority, this.colour);
        if (!entries.contains(entry)) {
            entries.add(entry);
        }
        applyHighestPriority(player, entries);
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        List<GlowEntry> entries = onlinePlayer.transientKVStore().getOrCreate(KEY_ACTIVE_GLOWS, ArrayList::new);
        entries.remove(new GlowEntry(this.priority, this.colour));
        if (entries.isEmpty()) {
            if (player.isGlowing()) {
                player.setGlowing(false);
            }
            Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
            Team currentTeam = scoreboard.getEntryTeam(player.getName());
            if (currentTeam != null && currentTeam.getName().startsWith(TEAM_PREFIX)) {
                currentTeam.removeEntry(player.getName());
                if (currentTeam.getEntries().isEmpty()) {
                    currentTeam.unregister();
                }
            }
        } else {
            applyHighestPriority(player, entries);
        }
    }

    public NamedTextColor getColour() {
        return this.colour;
    }

    public int getPriority() {
        return this.priority;
    }

    public static Optional<NamedTextColor> activeColour(@NotNull OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        if (!player.isGlowing()) {
            return Optional.empty();
        }
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getEntryTeam(player.getName());
        if (team == null || !team.getName().startsWith(TEAM_PREFIX)) {
            return Optional.empty();
        }
        String colourKey = team.getName().substring(TEAM_PREFIX.length());
        return Optional.ofNullable(NamedTextColor.NAMES.value(colourKey));
    }

    private static void applyHighestPriority(Player player, List<GlowEntry> entries) {
        GlowEntry winner = entries.stream()
                .max(Comparator.comparingInt(GlowEntry::priority))
                .orElseThrow();
        if (!player.isGlowing()) {
            player.setGlowing(true);
        }
        Team targetTeam = getOrCreateTeam(winner.colour());
        if (!targetTeam.hasEntry(player.getName())) {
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

    private record GlowEntry(int priority, NamedTextColor colour) {}
}
