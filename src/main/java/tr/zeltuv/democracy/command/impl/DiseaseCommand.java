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

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import tr.zeltuv.democracy.command.ICommand;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.ItemTreatment;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseData;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.UserManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

public class DiseaseCommand implements ICommand {

    private final UserManager userManager;
    private final DiseaseManager diseaseManager;

    public DiseaseCommand(@Nonnull UserManager userManager, @Nonnull DiseaseManager diseaseManager) {
        this.userManager = userManager;
        this.diseaseManager = diseaseManager;
    }

    @Override
    public String getCommandName() {
        return "disease";
    }

    public boolean hasPermission(CommandSender player, String s) {
        return player.hasPermission(Configuration.CONFIGURATION.getString("permissions.disease." + s));
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if (!this.hasPermission(sender, "main")) {
            sender.sendMessage(Configuration.message("no-perm", true));
            return;
        }
        switch (args.length) {
            case 1: {
                switch (args[0].toLowerCase()) {
                    case "list": {
                        if (!this.hasPermission(sender, "list")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        List<Component> messages = Configuration.MESSAGES.messages("disease-list");
                        for (int i = 0; i < messages.size() - 1; ++i) {
                            sender.sendMessage(messages.get(i));
                        }
                        Component elementFormat = messages.get(messages.size() - 1);
                        for (Disease disease : this.diseaseManager.getAllDiseases().values()) {
                            Component message = elementFormat.replaceText(b -> b.matchLiteral("%disease_id%")
                                    .replacement(disease.data().name()));
                            sender.sendMessage(message);
                        }
                        return;
                    }
                    case "curelist": {
                        if (!this.hasPermission(sender, "curelist")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        List<String> messages = Configuration.MESSAGES.getStringList("cure-list", true);
                        for (int i = 0; i < messages.size() - 1; ++i) {
                            sender.sendMessage(messages.get(i));
                        }
                        String elementFormat = messages.get(messages.size() - 1);
                        for (Treatment treatment : this.diseaseManager.treatmentRegistry().values()) {
                            StringJoiner stringJoiner = new StringJoiner(", ");
                            treatment.curedDiseases().forEach(stringJoiner::add);
                            sender.sendMessage(elementFormat.replace("%cure_id%", treatment.id()).replace("%cured_diseases%", stringJoiner.toString()));
                        }
                        return;
                    }
                    default:
                }
                break;
            }
            case 2: {
                switch (args[0].toLowerCase()) {
                    case "check": {
                        if (!this.hasPermission(sender, "check")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        String target = args[1];
                        Optional<OnlinePlayer> targetUser = this.userManager.getOnlinePlayer(target);
                        if (targetUser.isEmpty()) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        OnlinePlayer onlinePlayer = targetUser.get();
                        for (String s : onlinePlayer.getHealthCheckMessage()) {
                            sender.sendMessage(s);
                        }
                        return;
                    }
                    case "info": {
                        String id = args[1];
                        if (!this.hasPermission(sender, "info")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        Map<String, Disease> diseases = this.diseaseManager.getAllDiseases();
                        Disease disease2 = diseases.get(id);
                        if (disease2 == null) {
                            sender.sendMessage(Configuration.message("disease-not-found", true));
                            return;
                        }
                        Component message = buildDiseaseDisplayMessage(disease2);
                        sender.sendMessage(message);
                        return;
                    }
                    default:
                }
                break;
            }
            case 3: {
                switch (args[0].toLowerCase()) {
                    case "givecure": {
                        if (!this.hasPermission(sender, "givecure")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        String targetStr = args[1];
                        if (Bukkit.getPlayer(targetStr) == null) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        Optional<OnlinePlayer> onlinePlayer = this.userManager.getOnlinePlayer(targetStr);
                        if (onlinePlayer.isEmpty()) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = onlinePlayer.get();
                        GameModelRegistry<Treatment> treatments = this.diseaseManager.treatmentRegistry();
                        String id = args[2];
                        Optional<ItemTreatment> optionalTreatment = treatments.getTyped(id, ItemTreatment.class);
                        if (optionalTreatment.isEmpty()) {
                            sender.sendMessage(Configuration.message("cure-not-found", true));
                            return;
                        }
                        if (targetUser.getPlayer().getInventory().firstEmpty() == -1) {
                            sender.sendMessage(Configuration.message("inventory-full-other", true));
                            return;
                        }
                        ItemTreatment treatment = optionalTreatment.get();
                        targetUser.getPlayer().getInventory().addItem(treatment.itemStack());
                        targetUser.getPlayer().updateInventory();
                        Component message = Configuration.message("cure-received", true)
                                .replaceText(b -> b.matchLiteral("%cure_id%").replacement(treatment.id()));
                        targetUser.getPlayer().sendMessage(message);
                        return;
                    }
                    case "infect": {
                        String id;
                        if (!this.hasPermission(sender, "infect")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        String target = args[1];
                        if (Bukkit.getPlayer(target) == null) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        Optional<OnlinePlayer> onlinePlayer = this.userManager.getOnlinePlayer(target);
                        if (onlinePlayer.isEmpty()) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = onlinePlayer.get();
                        Map<String, Disease> diseases = this.diseaseManager.getAllDiseases();
                        if (!diseases.containsKey(id = args[2])) {
                            sender.sendMessage(Configuration.message("disease-not-found", true));
                            return;
                        }
                        Disease disease3 = diseases.get(id);
                        if (targetUser.getDiseases().containsKey(disease3.getId())) {
                            sender.sendMessage(Configuration.message("already-infected-other", true));
                            return;
                        }
                        Component playerName = targetUser.getPlayer().displayName();
                        Component message = Configuration.message("infected-other", true)
                                .replaceText(b -> b.matchLiteral("%target%").replacement(playerName));
                        sender.sendMessage(message);
                        disease3.infect(targetUser);
                        return;
                    }
                    case "cure": {
                        if (!this.hasPermission(sender, "cure")) {
                            sender.sendMessage(Configuration.message("no-perm", true));
                            return;
                        }
                        String target = args[1];
                        if (Bukkit.getPlayer(target) == null) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        Optional<OnlinePlayer> onlinePlayer = this.userManager.getOnlinePlayer(target);
                        if (onlinePlayer.isEmpty()) {
                            sender.sendMessage(Configuration.message("player-not-found", true));
                            return;
                        }
                        OnlinePlayer targetUser = onlinePlayer.get();
                        Map<String, Disease> diseases = this.diseaseManager.getAllDiseases();
                        String id = args[2];
                        if (id.equalsIgnoreCase("all")) {
                            Component playerName = targetUser.getPlayer().displayName();
                            Component message = Configuration.message("cured-other-all", true)
                                    .replaceText(b -> b.matchLiteral("%target%").replacement(playerName));
                            sender.sendMessage(message);
                            targetUser.getDiseases().values().forEach(disease -> disease.cure(targetUser));
                            return;
                        }
                        if (!diseases.containsKey(id)) {
                            sender.sendMessage(Configuration.message("disease-not-found", true));
                            return;
                        }
                        Disease disease4 = diseases.get(id);
                        if (!targetUser.getDiseases().containsKey(disease4.getId())) {
                            sender.sendMessage(Configuration.message("not-infected-other", true));
                            return;
                        }
                        Component playerName = targetUser.getPlayer().displayName();
                        Component message = Configuration.message("cured-other", true)
                                .replaceText(b -> b.matchLiteral("%target%").replacement(playerName))
                                .replaceText(b -> b.matchLiteral("%disease_id%").replacement(disease4.data().id()))
                                .replaceText(b -> b.matchLiteral("%disease_displayname%")
                                        .replacement(disease4.data().name()));
                        sender.sendMessage(message);
                        disease4.cure(targetUser);
                        return;
                    }
                    default:
                }
                break;
            }
            default:
        }
        Configuration.MESSAGES.getStringList("help-message", true).forEach(arg_0 -> sender.sendMessage(arg_0));
    }

    private Component buildDiseaseDisplayMessage(@Nonnull Disease disease) {
        DiseaseData data = disease.data();
        String id = data.id();
        Component displayName = data.name();
        Component description = data.description();
        Component symptoms = data.symptomsMessage();
        String contagious = disease.isContagious() ? "Yes" : "No";
        String spreadChance = NumberFormat.getPercentInstance().format(disease.getSpreadChance());
        String infectionChance = NumberFormat.getPercentInstance().format(disease.getInfectionChance());
        TextComponent.Builder methodBuilder = Component.text();
        for (InfectionCriteria criteria : disease.infectionCriteria()) {
            Component infectionMessage = criteria.buildInfectionMessage();
            Component line = Component.text("    - ", NamedTextColor.GRAY)
                    .append(infectionMessage);
            methodBuilder.append(infectionMessage.append(line)).appendNewline();
        }
        Component infectionMethod = methodBuilder.build();
        TextComponent.Builder builder = Component.text();
        for (String s : Configuration.MESSAGES.getStringList("disease-info", true)) {
            Component message = LegacyComponentSerializer.legacyAmpersand().deserialize(s);
            Component formatted =
                    message.replaceText(b -> b.matchLiteral("%disease_displayname%").replacement(displayName))
                            .replaceText(b -> b.matchLiteral("%disease_id%").replacement(id))
                            .replaceText(b -> b.matchLiteral("%disease_description%").replacement(description))
                            .replaceText(b -> b.matchLiteral("%disease_symptoms%").replacement(symptoms))
                            .replaceText(b -> b.matchLiteral("%disease_method%").replacement(infectionMethod))
                            .replaceText(b -> b.matchLiteral("%disease_contagious%").replacement(contagious))
                            .replaceText(b -> b.matchLiteral("%disease_chance%").replacement(infectionChance))
                            .replaceText(b -> b.matchLiteral("%disease_contagious_chance%").replacement(spreadChance));
            builder.append(formatted).appendNewline();
        }
        return builder.build();
    }
}

