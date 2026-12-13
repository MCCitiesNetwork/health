package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.Command;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import com.minecraftcitiesnetwork.health.DiseasePlugin;
import com.minecraftcitiesnetwork.health.command.BloodtestCommand;
import com.minecraftcitiesnetwork.health.command.CloudCommand;
import com.minecraftcitiesnetwork.health.command.GiveDiseaseCommand;
import com.minecraftcitiesnetwork.health.command.HelpCommand;
import com.minecraftcitiesnetwork.health.command.InfoGameModelCommand;
import com.minecraftcitiesnetwork.health.command.ListGameModelCommand;
import com.minecraftcitiesnetwork.health.command.ReloadCommand;
import com.minecraftcitiesnetwork.health.command.SetBasinCommand;
import com.minecraftcitiesnetwork.health.command.SideEffectsCommand;
import com.minecraftcitiesnetwork.health.command.SymptomsCommand;
import com.minecraftcitiesnetwork.health.command.TemperatureCommand;
import com.minecraftcitiesnetwork.health.command.TreatCommand;
import com.minecraftcitiesnetwork.health.command.VaccinesCommand;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.IManager;
import com.minecraftcitiesnetwork.health.utils.CollectionBuilder;
import com.minecraftcitiesnetwork.health.utils.ExecutorUtil;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CommandManager implements IManager {

    private final List<CloudCommand<CommandSourceStack>> commands;

    private final PaperCommandManager<CommandSourceStack> commandManager;
    private final HelpCommand<CommandSourceStack> helpCommand;

    public CommandManager(
            @NotNull DiseasePlugin plugin,
            @NotNull ExecutorUtil executorUtil,
            @NotNull PlayerManager playerManager,
            @NotNull DiseaseManager diseaseManager,
            @NotNull WashBasinManager washBasinManager,
            @NotNull MessageContainer messageContainer
            ) {
        this.commandManager = PaperCommandManager.builder()
                .executionCoordinator(ExecutionCoordinator.simpleCoordinator())
                .buildOnEnable(plugin);

        this.helpCommand = new HelpCommand<>(messageContainer);

        var diseaseRegistry = diseaseManager.diseaseRegistry();
        var symptomRegistry = diseaseManager.symptomRegistry();
        var treatmentRegistry = diseaseManager.treatmentRegistry();
        var vaccineRegistry = diseaseManager.vaccineRegistry();
        this.commands = new CollectionBuilder<CloudCommand<CommandSourceStack>>()
                .withAll(diseaseModelCommands(messageContainer, diseaseRegistry))
                .withAll(symptomModelCommands(messageContainer, symptomRegistry))
                .withAll(treatmentModelCommands(messageContainer, treatmentRegistry))
                .withAll(vaccineModelCommands(messageContainer, vaccineRegistry))
                .with(new SetBasinCommand<>(washBasinManager.washBasinController(), messageContainer))
                .with(new SymptomsCommand<>(messageContainer, playerManager))
                .with(new VaccinesCommand<>(messageContainer, playerManager))
                .with(new SideEffectsCommand<>(messageContainer, playerManager))
                .with(new TemperatureCommand<>(playerManager, messageContainer))
                .with(new TreatCommand<>(playerManager, diseaseRegistry, messageContainer))
                .with(new BloodtestCommand<>(messageContainer, playerManager, treatmentRegistry, playerManager.pluginConfiguration()))
                .with(this.helpCommand)
                .with(new ReloadCommand<>(messageContainer, executorUtil, plugin))
                .with(new GiveDiseaseCommand(diseaseRegistry, playerManager, messageContainer))
                .toList();
    }

    @NotNull
    private static List<CloudCommand<CommandSourceStack>> diseaseModelCommands(
            @NotNull MessageContainer messageContainer,
            @NotNull GameModelRegistry<Disease> registry
    ) {
        CommandUtil.MessageProvider<Disease> simpleProvider = CommandUtil::buildDiseaseMessage;
        CommandUtil.MessageProvider<Disease> detailedProvider = CommandUtil::buildDetailedDiseaseMessage;
        String permission = Permissions.LIST_DISEASES;
        return List.of(
                new InfoGameModelCommand<>(
                        Disease.class,
                        "disease",
                        permission,
                        registry,
                        messageContainer,
                        simpleProvider,
                        detailedProvider
                ),
                new ListGameModelCommand<>(
                        "diseases",
                        permission,
                        registry,
                        messageContainer,
                        "messages.disease-list.header",
                        CommandUtil::buildDiseaseListEntry
                )
        );
    }

    @NotNull
    private static List<CloudCommand<CommandSourceStack>> symptomModelCommands(
            @NotNull MessageContainer messageContainer,
            @NotNull GameModelRegistry<Symptom> registry
    ) {
        CommandUtil.MessageProvider<Symptom> simpleProvider = CommandUtil::buildSymptomMessage;
        CommandUtil.MessageProvider<Symptom> detailedProvider = CommandUtil::buildDetailedSymptomMessage;
        String permission = Permissions.LIST_SYMPTOMS;
        return List.of(
                new InfoGameModelCommand<>(
                        Symptom.class,
                        "symptom",
                        permission,
                        registry,
                        messageContainer,
                        simpleProvider,
                        detailedProvider
                ),
                new ListGameModelCommand<>(
                        "symptoms",
                        permission,
                        registry,
                        messageContainer,
                        "messages.symptom-list.header",
                        CommandUtil::buildSymptomListEntry
                )
        );
    }

    @NotNull
    private static List<CloudCommand<CommandSourceStack>> treatmentModelCommands(
            @NotNull MessageContainer messageContainer,
            @NotNull GameModelRegistry<Treatment> registry
    ) {
        CommandUtil.MessageProvider<Treatment> simpleProvider = CommandUtil::buildTreatmentMessage;
        CommandUtil.MessageProvider<Treatment> detailedProvider = CommandUtil::buildDetailedTreatmentMessage;
        String permission = Permissions.LIST_TREATMENTS;
        return List.of(
                new InfoGameModelCommand<>(
                        Treatment.class,
                        "treatment",
                        permission,
                        registry,
                        messageContainer,
                        simpleProvider,
                        detailedProvider
                ),
                new ListGameModelCommand<>(
                        "treatments",
                        permission,
                        registry,
                        messageContainer,
                        "messages.treatment-list.header",
                        CommandUtil::buildTreatmentListEntry
                )
        );
    }

    @NotNull
    private static List<CloudCommand<CommandSourceStack>> vaccineModelCommands(
            @NotNull MessageContainer messageContainer,
            @NotNull GameModelRegistry<Vaccine> registry
    ) {
        CommandUtil.MessageProvider<Vaccine> simpleProvider = CommandUtil::buildVaccineMessage;
        CommandUtil.MessageProvider<Vaccine> detailedProvider = CommandUtil::buildDetailedVaccineMessage;
        String permission = Permissions.LIST_VACCINES;
        return List.of(
                new InfoGameModelCommand<>(
                        Vaccine.class,
                        "vaccine",
                        permission,
                        registry,
                        messageContainer,
                        simpleProvider,
                        detailedProvider
                ),
                new ListGameModelCommand<>(
                        "vaccines",
                        permission,
                        registry,
                        messageContainer,
                        "messages.vaccine-list.header",
                        CommandUtil::buildVaccineListEntry
                )
        );
    }

    @Override
    public void load(Plugin plugin) {
        Command.Builder<CommandSourceStack> builder = this.commandManager.commandBuilder("health");
        for (CloudCommand<CommandSourceStack> command : this.commands) {
            var configuredBuilder = command.configure(builder);
            this.commandManager.command(configuredBuilder);
        }
        this.commandManager.command(builder.handler(this.helpCommand::handle));
    }

    @Override
    public void unload() {
        // commands won't change even if configuration changes
    }
}

