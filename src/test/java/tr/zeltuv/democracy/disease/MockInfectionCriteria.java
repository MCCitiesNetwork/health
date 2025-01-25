package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;

public class MockInfectionCriteria implements InfectionCriteria {

    private final boolean infectionAllowed;
    private final Component infectionMessage;

    public MockInfectionCriteria(boolean infectionAllowed, Component infectionMessage) {
        this.infectionAllowed = infectionAllowed;
        this.infectionMessage = infectionMessage;
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        return this.infectionAllowed;
    }

    @Override
    public @NotNull Component buildInfectionMessage(@NotNull MessageContainer messageContainer) {
        return this.infectionMessage;
    }
}
