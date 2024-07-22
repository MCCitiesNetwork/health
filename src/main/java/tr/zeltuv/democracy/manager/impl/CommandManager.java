/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.TabCompleter
 */
package tr.zeltuv.democracy.manager.impl;

import org.bukkit.plugin.java.JavaPlugin;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.command.ICommand;
import tr.zeltuv.democracy.command.impl.DiseaseCommand;
import tr.zeltuv.democracy.command.impl.DiseaseTabComplete;
import tr.zeltuv.democracy.command.impl.HealthCommand;
import tr.zeltuv.democracy.command.impl.TempCommand;
import tr.zeltuv.democracy.manager.IManager;

import javax.annotation.Nonnull;

public class CommandManager implements IManager {

    private final JavaPlugin plugin;
    private final PlayerManager playerManager;
    private final DiseaseManager diseaseManager;

    public CommandManager(
            @Nonnull JavaPlugin plugin,
            @Nonnull PlayerManager playerManager,
            @Nonnull DiseaseManager diseaseManager
    ) {
        this.plugin = plugin;
        this.playerManager = playerManager;
        this.diseaseManager = diseaseManager;
    }

    @Override
    public void load(DiseasePlugin plugin) {
        ICommand[] commands = new ICommand[]{
                new DiseaseCommand(this.playerManager, this.diseaseManager),
                new HealthCommand(this.playerManager),
                new TempCommand(this.playerManager)
        };
        ;
        for (ICommand command : commands) {
            this.register(command);
        }
        plugin.getCommand("disease").setTabCompleter(new DiseaseTabComplete(this.diseaseManager));
    }

    @Override
    public void unload() {
    }

    public void register(ICommand command) {
        this.plugin.getCommand(command.getCommandName()).setExecutor((commandSender, cmd, s, strings) -> {
            command.execute(commandSender, cmd, s, strings);
            return false;
        });
    }
}

