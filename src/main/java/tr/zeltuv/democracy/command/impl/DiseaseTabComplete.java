/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 */
package tr.zeltuv.democracy.command.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;

public class DiseaseTabComplete
implements TabCompleter {
    private DiseaseManager diseaseManager;

    public DiseaseTabComplete(DiseaseManager diseaseManager) {
        this.diseaseManager = diseaseManager;
    }

    public boolean hasPermission(CommandSender player, String s) {
        return player.hasPermission(Configuration.CONFIGURATION.getString("permissions.disease." + s));
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String s, String[] args) {
        if (args.length == 1) {
            return Stream.of("list", "curelist", "info", "infect", "cure", "givecure", "check").filter(s1 -> this.hasPermission(commandSender,
                    s1)).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("info") && this.hasPermission(commandSender, "info")) {
            return new ArrayList<>(this.diseaseManager.getAllDiseases().keySet());
        }
        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("infect") && this.hasPermission(commandSender, "infect")) {
                return new ArrayList<>(this.diseaseManager.getAllDiseases().keySet());
            }
            if (args[0].equalsIgnoreCase("cure") && this.hasPermission(commandSender, "cure")) {
                ArrayList<String> strings = new ArrayList<>(this.diseaseManager.getAllDiseases().keySet());
                strings.add("all");
                return strings;
            }
            if (args[0].equalsIgnoreCase("givecure") && this.hasPermission(commandSender, "givecure")) {
                return new ArrayList<>(this.diseaseManager.getCures().keySet());
            }
        }
        return null;
    }
}

