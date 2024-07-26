/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.TabCompleter
 */
package tr.zeltuv.democracy.manager.impl;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.CloudBukkitCapabilities;
import org.incendo.cloud.component.DefaultValue;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.minecraft.extras.AudienceProvider;
import org.incendo.cloud.minecraft.extras.MinecraftHelp;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.incendo.cloud.paper.PaperCommandManager;
import org.incendo.cloud.parser.standard.StringParser;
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

    private final List<CloudCommand<CommandSourceStack>> commands;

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
        var commandManager = PaperCommandManager.builder()
                .executionCoordinator(ExecutionCoordinator.simpleCoordinator())
                .buildOnEnable(plugin);

        Command.Builder<CommandSourceStack> builder = commandManager.commandBuilder("demcracyhealth", "health", "dh");
        for (CloudCommand<CommandSourceStack> command : this.commands) {
            var configuredBuilder = command.configure(builder);
            commandManager.command(configuredBuilder);
        }
        MinecraftHelp<CommandSourceStack> minecraftHelp = MinecraftHelp.<CommandSourceStack>builder()
                .commandManager(commandManager)
                .audienceProvider(CommandSourceStack::getSender)
                .commandPrefix("/help")
                .build();

        var helpCommand = builder.literal("help")
                .optional("query", StringParser.greedyStringParser(), DefaultValue.constant(""))
                .handler(ctx -> minecraftHelp.queryCommands(ctx.get("query"), ctx.sender()))
                .build();
        commandManager.command(helpCommand);

        int numCommands = commandManager.commands().size();
        plugin.getLogger().info("Registered " + numCommands + " commands!");
    }

    @Override
    public void unload() {
    }
}

