package tr.zeltuv.democracy.disease.infection;

import net.kyori.adventure.text.Component;
import tr.zeltuv.democracy.cache.OnlinePlayer;

import javax.annotation.Nonnull;

public interface InfectionCriteria {

    boolean canInfect(@Nonnull OnlinePlayer subject);

    @Nonnull Component buildInfectionMessage();

}
