/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.TabCompleter
 */
package tr.zeltuv.democracy.manager.impl;

import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.command.CloudCommand;
import tr.zeltuv.democracy.command.InfoDiseaseCommand;
import tr.zeltuv.democracy.command.InfoSymptomCommand;
import tr.zeltuv.democracy.command.InfoTreatmentCommand;
import tr.zeltuv.democracy.command.ListDiseasesCommand;
import tr.zeltuv.democracy.command.ListSymptomsCommand;
import tr.zeltuv.democracy.command.ListTreatmentsCommand;
import tr.zeltuv.democracy.command.SetBasinCommand;
import tr.zeltuv.democracy.command.SymptomsCommand;
import tr.zeltuv.democracy.command.TemperatureCommand;
import tr.zeltuv.democracy.command.TreatCommand;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.IManager;

import javax.annotation.Nonnull;
import java.util.List;

public class CommandManager implements IManager {

    private final List<CloudCommand<CommandSender>> commands;

    public CommandManager(
            @Nonnull PlayerManager playerManager,
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull WashBasinManager washBasinManager,
            @Nonnull MessageContainer messageContainer
            ) {
        var diseaseRegistry = diseaseManager.diseaseRegistry();
        var symptomRegistry = diseaseManager.symptomRegistry();
        var treatmentRegistry = diseaseManager.treatmentRegistry();
        this.commands = List.of(
                new InfoDiseaseCommand<>(diseaseRegistry, messageContainer),
                new InfoSymptomCommand<>(symptomRegistry, messageContainer),
                new InfoTreatmentCommand<>(treatmentRegistry, diseaseRegistry, messageContainer),
                new ListDiseasesCommand<>(diseaseRegistry, messageContainer),
                new ListSymptomsCommand<>(symptomRegistry, messageContainer),
                new ListTreatmentsCommand<>(treatmentRegistry, diseaseRegistry, messageContainer),
                new SetBasinCommand<>(washBasinManager.washBasinController(), messageContainer),
                new SymptomsCommand<>(messageContainer, playerManager),
                new TemperatureCommand<>(playerManager, messageContainer),
                new TreatCommand<>(playerManager, diseaseRegistry, messageContainer)
        );
    }

    @Override
    public void load(DiseasePlugin plugin) {
        var commandManager = LegacyPaperCommandManager.createNative(plugin, ExecutionCoordinator.simpleCoordinator());
        Command.Builder<CommandSender> builder = commandManager.commandBuilder("demcracyhealth", "health", "dh");
        for (CloudCommand<CommandSender> command : commands) {
            commandManager.command(command.configure(builder));
        }
    }

    @Override
    public void unload() {
    }
}

