package tr.zeltuv.democracy.disease.model.action;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GlowAction extends Action {

    // Team names are prefixed to avoid collisions with other plugins.
    // Paper 1.21.4 supports team names longer than the legacy 16-char limit.
    private static final String TEAM_PREFIX = "_dh_glow_";

    // Tracks all active glow entries per player. Entries are added on apply and
    // removed on remove. The highest-priority entry determines the displayed colour.
    // Deduplication by (priority, colour) prevents double-counting across reload cycles.
    private static final Map<UUID, List<GlowEntry>> ACTIVE_GLOWS = new HashMap<>();

    private final NamedTextColor colour;
    private final int priority;

    public GlowAction(int interval, @Nonnull NamedTextColor colour, int priority) {
        super(ActionType.GLOW, interval);
        this.colour = colour;
        this.priority = priority;
    }

    @Override
    public void apply(Player player) {
        List<GlowEntry> entries = ACTIVE_GLOWS.computeIfAbsent(player.getUniqueId(), k -> new ArrayList<>());

        // If the player is not currently glowing but we have stale entries, they are
        // left over from a previous session where remove() was never called (e.g. logout).
        // Clear them so the ref-count starts fresh for this session.
        if (!player.isGlowing() && !entries.isEmpty()) {
            entries.clear();
        }

        GlowEntry entry = new GlowEntry(this.priority, this.colour);
        if (!entries.contains(entry)) {
            entries.add(entry);
        }

        applyHighestPriority(player, entries);
    }

    @Override
    public void remove(Player player) {
        List<GlowEntry> entries = ACTIVE_GLOWS.get(player.getUniqueId());
        if (entries == null) {
            return;
        }

        entries.remove(new GlowEntry(this.priority, this.colour));

        if (entries.isEmpty()) {
            ACTIVE_GLOWS.remove(player.getUniqueId());
            if (player.isGlowing()) {
                player.setGlowing(false);
            }
            // Remove from whichever _dh_glow_* team they currently belong to.
            Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
            Team currentTeam = scoreboard.getEntryTeam(player.getName());
            if (currentTeam != null && currentTeam.getName().startsWith(TEAM_PREFIX)) {
                currentTeam.removeEntry(player.getName());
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

    private static void applyHighestPriority(Player player, List<GlowEntry> entries) {
        GlowEntry winner = entries.stream()
                .max(Comparator.comparingInt(GlowEntry::priority))
                .orElseThrow();
        if (!player.isGlowing()) {
            player.setGlowing(true);
        }
        Team targetTeam = getOrCreateTeam(winner.colour());
        if (!targetTeam.hasEntry(player.getName())) {
            // addEntry automatically removes the player from their previous team.
            targetTeam.addEntry(player.getName());
        }
    }

    @Nonnull
    private static Team getOrCreateTeam(@Nonnull NamedTextColor colour) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        String name = teamName(colour);
        Team team = scoreboard.getTeam(name);
        if (team == null) {
            team = scoreboard.registerNewTeam(name);
            team.color(colour);
        }
        return team;
    }

    @Nonnull
    private static String teamName(@Nonnull NamedTextColor colour) {
        return TEAM_PREFIX + NamedTextColor.NAMES.key(colour);
    }

    private record GlowEntry(int priority, NamedTextColor colour) {}
}
