/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.TabCompleter
 */
package tr.zeltuv.democracy.manager.impl;

import org.bukkit.command.TabCompleter;
import tr.zeltuv.democracy.DiseasePlugin;
import tr.zeltuv.democracy.command.ICommand;
import tr.zeltuv.democracy.command.impl.DiseaseCommand;
import tr.zeltuv.democracy.command.impl.DiseaseTabComplete;
import tr.zeltuv.democracy.command.impl.HealthCommand;
import tr.zeltuv.democracy.command.impl.TempCommand;
import tr.zeltuv.democracy.manager.IManager;

public class CommandManager
implements IManager {
    private DiseasePlugin plugin;
    private ICommand[] commands = new ICommand[]{new DiseaseCommand(), new HealthCommand(), new TempCommand()};

    @Override
    public void load(DiseasePlugin plugin) {
        this.plugin = plugin;
        for (ICommand command : this.commands) {
            this.register(command);
        }
        plugin.getCommand("disease").setTabCompleter((TabCompleter)new DiseaseTabComplete(plugin.diseaseManager));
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

