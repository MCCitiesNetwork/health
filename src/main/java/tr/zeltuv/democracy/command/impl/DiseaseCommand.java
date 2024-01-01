/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.inventory.ItemStack
 */
package tr.zeltuv.democracy.command.impl;

import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.cache.OnlinePlayer;
import tr.zeltuv.democracy.command.ICommand;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.InfectionType;
import tr.zeltuv.democracy.disease.craft.Cure;
import tr.zeltuv.democracy.disease.infection.BiomeInfection;
import tr.zeltuv.democracy.disease.infection.ConsumeInfection;
import tr.zeltuv.democracy.disease.infection.DamageInfection;
import tr.zeltuv.democracy.disease.infection.MobDamageInfection;
import tr.zeltuv.democracy.disease.infection.ProximityInfection;
import tr.zeltuv.democracy.disease.infection.TemperatureInfection;

public class DiseaseCommand
implements ICommand {
    @Override
    public String getCommandName() {
        return "disease";
    }

    public boolean hasPermission(CommandSender player, String s) {
        return player.hasPermission(Configuration.CONFIGURATION.getString("permissions.disease." + s));
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        DiseasePlugin diseasePlugin = DiseasePlugin.get();
        if (!this.hasPermission(sender, "main")) {
            sender.sendMessage(Configuration.getMessage("no-perm", true));
            return;
        }
        switch (args.length) {
            case 1: {
                switch (args[0].toLowerCase()) {
                    case "list": {
                        if (!this.hasPermission(sender, "list")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        List<String> messages = Configuration.MESSAGES.getStringList("disease-list", true);
                        for (int i = 0; i < messages.size() - 1; ++i) {
                            sender.sendMessage(messages.get(i));
                        }
                        String elementFormat = messages.get(messages.size() - 1);
                        for (Disease allDisease : diseasePlugin.diseaseManager.getAllDiseases().values()) {
                            sender.sendMessage(elementFormat.replace("%disease_id%", allDisease.getId()).replace("%disease_displayname%", allDisease.getDisplayName()));
                        }
                        return;
                    }
                    case "curelist": {
                        if (!this.hasPermission(sender, "curelist")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        List<String> messages = Configuration.MESSAGES.getStringList("cure-list", true);
                        for (int i = 0; i < messages.size() - 1; ++i) {
                            sender.sendMessage(messages.get(i));
                        }
                        String elementFormat = messages.get(messages.size() - 1);
                        for (Cure cure : diseasePlugin.diseaseManager.getCures().values()) {
                            StringJoiner stringJoiner = new StringJoiner(", ");
                            cure.getCuredDiseases().forEach(stringJoiner::add);
                            sender.sendMessage(elementFormat.replace("%cure_id%", cure.getId()).replace("%cured_diseases%", stringJoiner.toString()));
                        }
                        return;
                    }
                }
                break;
            }
            case 2: {
                switch (args[0].toLowerCase()) {
                    case "check": {
                        if (!this.hasPermission(sender, "check")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        String target = args[1];
                        if (Bukkit.getPlayer((String)target) == null) {
                            sender.sendMessage(Configuration.getMessage("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = diseasePlugin.userManager.getUsers().get(Bukkit.getPlayer((String)target));
                        for (String s : targetUser.getHealthCheckMessage()) {
                            sender.sendMessage(s);
                        }
                        return;
                    }
                    case "info": {
                        String id;
                        if (!this.hasPermission(sender, "info")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        Map<String, Disease> diseases = diseasePlugin.diseaseManager.getAllDiseases();
                        if (!diseases.containsKey(id = args[1])) {
                            sender.sendMessage(Configuration.getMessage("disease-not-found", true));
                            return;
                        }
                        Disease disease2 = diseases.get(id);
                        String displayName = disease2.getDisplayName();
                        String description = disease2.getDescription();
                        String symptoms = disease2.getSymptomsMessage();
                        InfectionType infectionType = disease2.getInfectionType();
                        String infectionMethod = "";
                        String contagious = disease2.isContagious() ? "Yes" : "No";
                        double contagiousChance = disease2.getContagiousChance();
                        double infectionChance = disease2.getInfectionChance();
                        switch (infectionType) {
                            case TEMPERATURE: {
                                TemperatureInfection temperatureInfection = (TemperatureInfection)disease2;
                                infectionMethod = Configuration.getMessage("temperature-method-info", false).replace("%operator%", temperatureInfection.getOperator() == InfectionType.Operator.MORE ? ">" : "<").replace("%temp%", "" + temperatureInfection.getTemp());
                                break;
                            }
                            case CONSUME: {
                                ConsumeInfection consumeInfection = (ConsumeInfection)disease2;
                                StringJoiner stringJoiner = new StringJoiner(", ");
                                consumeInfection.getMaterials().forEach(material -> stringJoiner.add(material.name().toUpperCase().charAt(0) + material.name().substring(1).toLowerCase()));
                                infectionMethod = Configuration.getMessage("consume-method-info", false).replace("%item%", stringJoiner.toString());
                                break;
                            }
                            case PROXIMITY: {
                                ProximityInfection proximityInfection = (ProximityInfection)disease2;
                                StringJoiner stringJoiner = new StringJoiner(", ");
                                proximityInfection.getEntityTypes().forEach((entityType, integer) -> stringJoiner.add(("" + entityType.name().charAt(0)).toUpperCase() + entityType.name().substring(1).toLowerCase() + " (" + integer + " block)"));
                                infectionMethod = Configuration.getMessage("proximity-method-info", false).replace("%list%", stringJoiner.toString());
                                break;
                            }
                            case DAMAGE: {
                                Disease damageInfection = (DamageInfection)disease2;
                                StringJoiner stringJoiner = new StringJoiner(", ");
                                ((DamageInfection)damageInfection).getDamages().forEach((damageCause, integer) -> stringJoiner.add(("" + damageCause.name().charAt(0)).toUpperCase() + damageCause.name().substring(1).toLowerCase() + " (" + integer + " block)"));
                                infectionMethod = Configuration.getMessage("damage-method-info", false).replace("%list%", stringJoiner.toString());
                                break;
                            }
                            case BIOME: {
                                BiomeInfection biomeInfection = (BiomeInfection)disease2;
                                StringJoiner stringJoiner = new StringJoiner(", ");
                                biomeInfection.getBiomes().forEach(biome -> stringJoiner.add(("" + biome.name().charAt(0)).toUpperCase() + biome.name().substring(1).toLowerCase()));
                                infectionMethod = Configuration.getMessage("biome-method-info", false).replace("%list%", stringJoiner.toString());
                                break;
                            }
                            case MOBDAMAGE: {
                                Disease damageInfection = (MobDamageInfection)disease2;
                                String entityName = ((MobDamageInfection)damageInfection).getEntityType().name().charAt(0) + ((MobDamageInfection)damageInfection).getEntityType().name().replaceFirst("" + ((MobDamageInfection)damageInfection).getEntityType().name().charAt(0), "").toLowerCase();
                                infectionMethod = Configuration.getMessage("mobdamage-method-info", false).replace("%entity%", entityName);
                            }
                        }
                        for (String s : Configuration.MESSAGES.getStringList("disease-info", true)) {
                            sender.sendMessage(s.replace("%disease_displayname%", displayName).replace("%disease_id%", id).replace("%disease_description%", description).replace("%disease_symptoms%", symptoms).replace("%disease_type%", infectionType.name()).replace("%disease_method%", infectionMethod).replace("%disease_contagious%", contagious).replace("%disease_chance%", "" + infectionChance).replace("%disease_contagious_chance%", "" + contagiousChance));
                        }
                        return;
                    }
                }
                break;
            }
            case 3: {
                switch (args[0].toLowerCase()) {
                    case "givecure": {
                        String id;
                        if (!this.hasPermission(sender, "givecure")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        String targetStr = args[1];
                        if (Bukkit.getPlayer((String)targetStr) == null) {
                            sender.sendMessage(Configuration.getMessage("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = diseasePlugin.userManager.getUsers().get(Bukkit.getPlayer((String)targetStr));
                        Map<String, Cure> cures = diseasePlugin.diseaseManager.getCures();
                        if (!cures.containsKey(id = args[2])) {
                            sender.sendMessage(Configuration.getMessage("cure-not-found", true));
                            return;
                        }
                        Cure cure = cures.get(id);
                        if (targetUser.getPlayer().getInventory().firstEmpty() == -1) {
                            sender.sendMessage(Configuration.getMessage("inventory-full-other", true));
                            return;
                        }
                        targetUser.getPlayer().getInventory().addItem(new ItemStack[]{cure.getItem(1)});
                        targetUser.getPlayer().updateInventory();
                        targetUser.getPlayer().sendMessage(Configuration.getMessage("cure-received", true).replace("%cure_id%", cure.getId()));
                        return;
                    }
                    case "infect": {
                        String id;
                        if (!this.hasPermission(sender, "infect")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        String target = args[1];
                        if (Bukkit.getPlayer((String)target) == null) {
                            sender.sendMessage(Configuration.getMessage("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = diseasePlugin.userManager.getUsers().get(Bukkit.getPlayer((String)target));
                        Map<String, Disease> diseases = diseasePlugin.diseaseManager.getAllDiseases();
                        if (!diseases.containsKey(id = args[2])) {
                            sender.sendMessage(Configuration.getMessage("disease-not-found", true));
                            return;
                        }
                        Disease disease3 = diseases.get(id);
                        if (targetUser.getDiseases().containsKey(disease3.getId())) {
                            sender.sendMessage(Configuration.getMessage("already-infected-other", true));
                            return;
                        }
                        sender.sendMessage(Configuration.getMessage("infected-other", true).replace("%target%", targetUser.getPlayer().getName()));
                        disease3.infect(targetUser);
                        return;
                    }
                    case "cure": {
                        if (!this.hasPermission(sender, "cure")) {
                            sender.sendMessage(Configuration.getMessage("no-perm", true));
                            return;
                        }
                        String target = args[1];
                        if (Bukkit.getPlayer((String)target) == null) {
                            sender.sendMessage(Configuration.getMessage("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = diseasePlugin.userManager.getUsers().get(Bukkit.getPlayer((String)target));
                        Map<String, Disease> diseases = diseasePlugin.diseaseManager.getAllDiseases();
                        String id = args[2];
                        if (id.equalsIgnoreCase("all")) {
                            sender.sendMessage(Configuration.getMessage("cured-other-all", true).replace("%target%", targetUser.getPlayer().getName()));
                            targetUser.getDiseases().values().forEach(disease -> disease.cure(targetUser));
                            return;
                        }
                        if (!diseases.containsKey(id)) {
                            sender.sendMessage(Configuration.getMessage("disease-not-found", true));
                            return;
                        }
                        Disease disease4 = diseases.get(id);
                        if (!targetUser.getDiseases().containsKey(disease4.getId())) {
                            sender.sendMessage(Configuration.getMessage("not-infected-other", true));
                            return;
                        }
                        sender.sendMessage(Configuration.getMessage("cured-other", true).replace("%target%", targetUser.getPlayer().getName()).replace("%disease_id%", disease4.getId()).replace("%disease_displayname%", disease4.getDisplayName()));
                        disease4.cure(targetUser);
                        return;
                    }
                }
            }
        }
        Configuration.MESSAGES.getStringList("help-message", true).forEach(arg_0 -> ((CommandSender)sender).sendMessage(arg_0));
    }
}

