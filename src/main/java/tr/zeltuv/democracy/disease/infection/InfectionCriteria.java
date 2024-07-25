package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;

public interface InfectionCriteria {

    boolean canInfect(@Nonnull OnlinePlayer subject);

    @Nonnull
    Component buildInfectionMessage(@Nonnull MessageContainer messageContainer);

}
