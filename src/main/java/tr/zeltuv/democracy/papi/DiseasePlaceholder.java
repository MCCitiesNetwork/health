/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.expansion.PlaceholderExpansion
 *  org.bukkit.entity.Player
 *  org.jetbrains.annotations.NotNull
 *  org.jetbrains.annotations.Nullable
 */
package tr.zeltuv.democracy.papi;

import java.util.StringJoiner;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.utils.Utils;

public class DiseasePlaceholder
extends PlaceholderExpansion {
    @NotNull
    public String getIdentifier() {
        return "democracydiseases";
    }

    @NotNull
    public String getAuthor() {
        return "Zeltuv";
    }

    @NotNull
    public String getVersion() {
        return "3.0";
    }

    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        DiseasePlugin plugin = DiseasePlugin.get();
        OnlinePlayer onlinePlayer = plugin.userManager.getUsers().get(player);
        if (onlinePlayer == null) {
            return "Loading ...";
        }
        switch (params.toLowerCase()) {
            case "temp": {
                return Utils.format(onlinePlayer.getTemperature());
            }
            case "diseases": {
                StringJoiner stringJoiner = new StringJoiner(", ");
                onlinePlayer.getDiseases().forEach((s, disease) -> stringJoiner.add(disease.getDisplayName()));
                return onlinePlayer.getDiseases().isEmpty() ? Configuration.CONFIGURATION.getString("placeholder-none", true) : stringJoiner.toString();
            }
        }
        return "Wrong Placeholder";
    }
}

