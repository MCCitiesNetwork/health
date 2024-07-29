package tr.zeltuv.democracy.command;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.component.DefaultValue;
import org.incendo.cloud.minecraft.extras.MinecraftHelp;
import org.incendo.cloud.parser.standard.StringParser;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

public class HelpCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private final MinecraftHelp<C> minecraftHelp;

    public HelpCommand(@Nonnull MinecraftHelp<C> minecraftHelp) {
        this.minecraftHelp = minecraftHelp;
    }

    public static <C extends CommandSourceStack> HelpCommand<C> createSimple(@Nonnull CommandManager<C> commandManager) {
        MinecraftHelp<C> minecraftHelp = MinecraftHelp.<C>builder()
                .commandManager(commandManager)
                .audienceProvider(CommandSourceStack::getSender)
                .commandPrefix("/help")
                .build();
        return new HelpCommand<>(minecraftHelp);
    }

    @NotNull
    @Override
    public Command.Builder<C> configure(@NotNull Command.Builder<C> builder) {
        return builder.literal("help")
                .optional("query", StringParser.greedyStringParser(), DefaultValue.constant(""))
                .handler(ctx -> this.minecraftHelp.queryCommands(ctx.get("query"), ctx.sender()));
    }
}
