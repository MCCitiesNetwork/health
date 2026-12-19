package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import com.minecraftcitiesnetwork.health.TestState;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class TreatCommandTest {

    @RegisterExtension
    private final TestState testState = new TestState();
    private Player medic;
    private Player patient;

    @BeforeEach
    void init() {
        this.medic = this.testState.server().addPlayer();
        this.patient = this.testState.server().addPlayer();
    }

    @Test
    void treatingYourselfNeedsNothingMore() {
        Assertions.assertTrue(TreatCommand.mayTreat(this.medic, this.medic));
    }

    @Test
    void treatingSomeoneElseNeedsOthers() {
        Assertions.assertFalse(TreatCommand.mayTreat(this.medic, this.patient));

        this.medic.addAttachment(this.testState.plugin(), Permissions.TREAT_OTHERS, true);

        Assertions.assertTrue(TreatCommand.mayTreat(this.medic, this.patient));
    }

    @Test
    void theConsoleMayTreatAnyone() {
        Assertions.assertTrue(TreatCommand.mayTreat(this.testState.server().getConsoleSender(), this.patient));
    }
}
