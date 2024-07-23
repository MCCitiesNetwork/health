package tr.zeltuv.democracy.command;

import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.flag.CommandFlag;
import tr.zeltuv.democracy.command.util.RegistryParser;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.util.Collection;

public class TreatCommand<C> implements CloudCommand<C> {

    private static final CloudKey<Player> KEY_PLAYER = CloudKey.of("player", Player.class);

    private final CommandFlag<Disease> diseaseFlag;
    private final PlayerManager playerManager;

    public TreatCommand(@Nonnull PlayerManager playerManager, @Nonnull GameModelRegistry<Disease> diseaseRegistry) {
        this.playerManager = playerManager;
        this.diseaseFlag = CommandFlag.builder("disease")
                .withAliases("d")
                .asRepeatable()
                .withComponent(RegistryParser.registryParser(Disease.class, diseaseRegistry))
                .build();
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("temperature")
                .permission("democracyhealth.admin.treat")
                .required(KEY_PLAYER, PlayerParser.playerParser())
                .flag(this.diseaseFlag)
                .handler(this::handle);
    }

    private void handle(@Nonnull CommandContext<C> context) {
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(context.get(KEY_PLAYER));
        if (onlinePlayer == null) {
            return;
        }
        if (!context.flags().contains(this.diseaseFlag)) {
            // cure all
            onlinePlayer.removeAllDiseases();
            // FIXME add message?
            return;
        }
        Collection<Disease> toCure = context.flags().getAll(this.diseaseFlag);
        for (Disease disease : toCure) {
            onlinePlayer.removeDisease(disease);
            // FIXME add message?
        }
    }
}
