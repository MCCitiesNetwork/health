package com.minecraftcitiesnetwork.health.manager.impl;

import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.command.PlayerReadoutCommand;
import com.minecraftcitiesnetwork.health.command.util.BloodReading;
import com.minecraftcitiesnetwork.health.command.util.ModelView;
import com.minecraftcitiesnetwork.health.command.util.PlayerTarget;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.basin.WashBasinController;
import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.incendo.cloud.Command;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import com.minecraftcitiesnetwork.health.DiseasePlugin;
import com.minecraftcitiesnetwork.health.command.CloudCommand;
import com.minecraftcitiesnetwork.health.command.GiveDiseaseCommand;
import com.minecraftcitiesnetwork.health.command.HelpCommand;
import com.minecraftcitiesnetwork.health.command.InfoGameModelCommand;
import com.minecraftcitiesnetwork.health.command.ListGameModelCommand;
import com.minecraftcitiesnetwork.health.command.ReloadCommand;
import com.minecraftcitiesnetwork.health.command.SetBasinCommand;
import com.minecraftcitiesnetwork.health.command.TemperatureCommand;
import com.minecraftcitiesnetwork.health.command.TreatCommand;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.Executor;

public class CommandManager {

    private final List<CloudCommand> commands;

    private final PaperCommandManager<CommandSourceStack> commandManager;
    private final HelpCommand helpCommand;

    public CommandManager(
            @NotNull DiseasePlugin plugin,
            @NotNull Executor mainThreadExecutor,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull PlayerManager playerManager,
            @NotNull DiseaseManager diseaseManager,
            @NotNull WashBasinController washBasinController,
            @NotNull MessageContainer messageContainer
            ) {
        this.commandManager = PaperCommandManager.builder()
                .executionCoordinator(ExecutionCoordinator.simpleCoordinator())
                .buildOnEnable(plugin);

        this.helpCommand = new HelpCommand(messageContainer);

        var diseaseRegistry = diseaseManager.diseaseRegistry();
        var symptomRegistry = diseaseManager.symptomRegistry();
        var treatmentRegistry = diseaseManager.treatmentRegistry();
        var vaccineRegistry = diseaseManager.vaccineRegistry();
        this.commands = List.of(
                new InfoGameModelCommand<>(ModelView.DISEASE, Permissions.LIST_DISEASES, diseaseRegistry, messageContainer),
                new ListGameModelCommand<>(ModelView.DISEASE, Permissions.LIST_DISEASES, diseaseRegistry, messageContainer),
                new InfoGameModelCommand<>(ModelView.SYMPTOM, Permissions.LIST_SYMPTOMS, symptomRegistry, messageContainer),
                new ListGameModelCommand<>(ModelView.SYMPTOM, Permissions.LIST_SYMPTOMS, symptomRegistry, messageContainer),
                new InfoGameModelCommand<>(ModelView.TREATMENT, Permissions.LIST_TREATMENTS, treatmentRegistry,
                        messageContainer),
                new ListGameModelCommand<>(ModelView.TREATMENT, Permissions.LIST_TREATMENTS, treatmentRegistry,
                        messageContainer),
                new InfoGameModelCommand<>(ModelView.VACCINE, Permissions.LIST_VACCINES, vaccineRegistry, messageContainer),
                new ListGameModelCommand<>(ModelView.VACCINE, Permissions.LIST_VACCINES, vaccineRegistry, messageContainer),
                new SetBasinCommand(washBasinController, messageContainer),
                new PlayerReadoutCommand<>("symptoms", Permissions.SYMPTOMS,
                        new PlayerTarget(Permissions.SYMPTOMS_OTHERS, playerManager, messageContainer), messageContainer,
                        "messages.player-symptoms.header", "messages.player-symptoms.none",
                        OnlinePlayer::flattenActiveSymptoms, CommandUtil::buildPlayerSymptomsMessage),
                new PlayerReadoutCommand<>("vaccines", Permissions.VACCINES,
                        new PlayerTarget(Permissions.VACCINES_OTHERS, playerManager, messageContainer), messageContainer,
                        "messages.player-vaccines.header", "messages.player-vaccines.none",
                        player -> player.getVaccines().values(), ModelView.VACCINE::listEntry),
                new PlayerReadoutCommand<>("sideeffects", Permissions.SIDE_EFFECTS,
                        new PlayerTarget(Permissions.SIDE_EFFECTS_OTHERS, playerManager, messageContainer),
                        messageContainer, "messages.player-side-effects.header", "messages.player-side-effects.none",
                        OnlinePlayer::flattenActiveSideEffects, CommandUtil::buildPlayerSymptomsMessage),
                new PlayerReadoutCommand<>("bloodtest", Permissions.BLOOD_TEST,
                        new PlayerTarget(Permissions.BLOOD_TEST_OTHERS, playerManager, messageContainer), messageContainer,
                        "messages.player-bloodtest.header", "messages.player-bloodtest.none",
                        BloodReading::of, BloodReading.line(treatmentRegistry, pluginConfiguration)),
                new TemperatureCommand(pluginConfiguration, playerManager, messageContainer),
                new TreatCommand(playerManager, diseaseRegistry, messageContainer),
                this.helpCommand,
                new ReloadCommand(messageContainer, mainThreadExecutor, plugin),
                new GiveDiseaseCommand(diseaseRegistry, playerManager, messageContainer));
    }

    /** Called once: the commands stay the same when the configuration is reloaded. */
    public void register() {
        Command.Builder<CommandSourceStack> builder = this.commandManager.commandBuilder("health");
        for (CloudCommand command : this.commands) {
            this.commandManager.command(command.configure(builder));
        }
        this.commandManager.command(builder.handler(this.helpCommand::handle));
    }
}
