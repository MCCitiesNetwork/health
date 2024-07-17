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

import java.util.Iterator;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.utils.Utils;

import javax.annotation.Nonnull;

public class DiseasePlaceholder extends PlaceholderExpansion {

    private final UserManager userManager;

    public DiseasePlaceholder(@Nonnull UserManager userManager) {
        this.userManager = userManager;
    }

    @NotNull
    public String getIdentifier() {
        return "DemocracyHealth";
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
        OnlinePlayer onlinePlayer = this.userManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return "Loading ...";
        }
        switch (params.toLowerCase()) {
            case "temp": {
                return Utils.format(onlinePlayer.getTemperature());
            }
            case "diseases": {
                TextComponent.Builder builder = Component.text();
                Iterator<Disease> iterator = onlinePlayer.getDiseases().values().iterator();
                if (!iterator.hasNext()) {
                    return Configuration.CONFIGURATION.getString("placeholder-none", true);
                }
                Component delimiter = Component.text(", ");
                while (iterator.hasNext()) {
                    Disease disease = iterator.next();
                    builder.append(disease.data().name());
                    if (iterator.hasNext()) {
                        builder.append(delimiter).appendNewline();
                    }
                }
                return LegacyComponentSerializer.legacySection().serialize(builder.build());
            }
        }
        return "Wrong Placeholder";
    }
}

