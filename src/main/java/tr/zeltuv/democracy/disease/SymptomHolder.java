package tr.zeltuv.democracy.disease;

import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;

public interface SymptomHolder {

    void applySymptoms(@Nonnull OnlinePlayer onlinePlayer, @Nonnull Collection<Symptom> symptoms);

    @Nonnull
    List<Symptom> activeSymptoms(@Nonnull OnlinePlayer onlinePlayer);

    void applyEffects(@Nonnull OnlinePlayer onlinePlayer);

    void removeEffects(@Nonnull OnlinePlayer onlinePlayer);

}
