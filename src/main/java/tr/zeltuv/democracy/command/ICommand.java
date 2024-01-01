/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 */
package tr.zeltuv.democracy.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public interface ICommand {
    public String getCommandName();

    public void execute(CommandSender var1, Command var2, String var3, String[] var4);
}

