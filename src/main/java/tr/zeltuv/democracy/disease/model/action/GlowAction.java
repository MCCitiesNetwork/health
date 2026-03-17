package tr.zeltuv.democracy.disease.model.action;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Keys;
import tr.zeltuv.democracy.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GlowAction extends Action {

    // Team names are prefixed to avoid collisions with other plugins.
    // Paper 1.21.4 supports team names longer than the legacy 16-char limit.
    private static final String TEAM_PREFIX = "_dh_glow_";

    @SuppressWarnings("unchecked")
    private static final TypedKey<ArrayList<GlowEntry>> KEY_ACTIVE_GLOWS =
            new TypedKey<>((Class<ArrayList<GlowEntry>>) (Class<?>) ArrayList.class,
                    Keys.create("glow-active"));

    private final NamedTextColor colour;
    private final int priority;

    public GlowAction(int interval, @Nonnull NamedTextColor colour, int priority) {
        super(ActionType.GLOW, interval);
        this.colour = colour;
        this.priority = priority;
    }

    @Override
    public void apply(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        ArrayList<GlowEntry> entries = onlinePlayer.transientKVStore()
                .getOrCreate(KEY_ACTIVE_GLOWS, ArrayList::new);
        GlowEntry entry = new GlowEntry(this.priority, this.colour);
        if (!entries.contains(entry)) {
            entries.add(entry);
        }
        applyHighestPriority(player, entries);
    }

    @Override
    public void remove(OnlinePlayer onlinePlayer) {
        Player player = onlinePlayer.getPlayer();
        ArrayList<GlowEntry> entries = onlinePlayer.transientKVStore()
                .getOrCreate(KEY_ACTIVE_GLOWS, ArrayList::new);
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
