package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.TestModels;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.stream.IntStream;

/** A vaccine dose either takes or does not, once, and protects until it expires if it took. */
class VaccineProtectionTest {

    private static final int PLAYERS = 10_000;
    private static final Instant EXPIRY = Instant.parse("2026-12-24T12:00:00Z");

    @RegisterExtension
    private final TestState testState = new TestState();
    private final Disease flu = TestModels.disease("flu");

    private static UUID player(int index) {
        return new UUID(index, index * 31L + 7);
    }

    private static VaccineRecord dose(Instant expiry) {
        return new VaccineRecord("flu-shot", expiry);
    }

    private long protectedPlayers(double rate) {
        Vaccine vaccine = TestModels.vaccine("flu-shot", rate, this.flu);
        return IntStream.range(0, PLAYERS).filter(i -> vaccine.doseTook(player(i), dose(EXPIRY))).count();
    }

    @Test
    void theShareOfDosesThatTakeIsTheProtectionRate() {
        Assertions.assertEquals(0, protectedPlayers(0));
        Assertions.assertEquals(PLAYERS, protectedPlayers(100));
        Assertions.assertEquals(0.9, protectedPlayers(90) / (double) PLAYERS, 0.02);
        Assertions.assertEquals(0.2, protectedPlayers(20) / (double) PLAYERS, 0.02);
    }

    /**
     * Doses already given are decided by the stored player, vaccine and expiry. A change to how that is worked out
     * would decide every one of them again, so the outcome is pinned here, just either side of each dose's draw.
     */
    @ParameterizedTest
    @CsvSource({
            "00000000-0000-0000-0000-000000000001, 9.9, 10.0",
            "3f2504e0-4f89-11d3-9a0c-0305e82c3301, 75.4, 75.5",
            "c56a4180-65aa-42ec-a945-5fd21dec0538, 26.0, 26.1"
    })
    void dosesAlreadyGivenKeepTheirOutcome(String player, double rateItMisses, double rateItTakesAt) {
        UUID uuid = UUID.fromString(player);

        Assertions.assertFalse(TestModels.vaccine("flu-shot", rateItMisses, this.flu).doseTook(uuid, dose(EXPIRY)));
        Assertions.assertTrue(TestModels.vaccine("flu-shot", rateItTakesAt, this.flu).doseTook(uuid, dose(EXPIRY)));
    }

    @Test
    void raisingTheRateTakesProtectionFromNobody() {
        Vaccine before = TestModels.vaccine("flu-shot", 50, this.flu);
        Vaccine after = TestModels.vaccine("flu-shot", 60, this.flu);

        IntStream.range(0, PLAYERS).filter(i -> before.doseTook(player(i), dose(EXPIRY)))
                .forEach(i -> Assertions.assertTrue(after.doseTook(player(i), dose(EXPIRY))));
    }

    @Test
    void aNewDoseIsDecidedAgain() {
        Vaccine vaccine = TestModels.vaccine("flu-shot", 50, this.flu);

        long took = IntStream.range(0, 1000)
                .filter(day -> vaccine.doseTook(player(1), dose(EXPIRY.plus(day, ChronoUnit.DAYS)))).count();

        Assertions.assertTrue(took > 400 && took < 600, "took " + took);
    }

    @Test
    void aDoseTakesTheSameWayAfterItsExpiryIsSavedToTheSecond() {
        Vaccine vaccine = TestModels.vaccine("flu-shot", 50, this.flu);
        Instant precise = EXPIRY.plusNanos(123_456_789);

        IntStream.range(0, PLAYERS).forEach(i -> Assertions.assertEquals(
                vaccine.doseTook(player(i), dose(precise)),
                vaccine.doseTook(player(i), dose(precise.truncatedTo(ChronoUnit.SECONDS)))));
    }

    /** How many of 200 chances to catch flu the player would catch it at. */
    private long vulnerableChecks(OnlinePlayer player) {
        return IntStream.range(0, 200).filter(check -> player.isVulnerableTo(this.flu)).count();
    }

    @Test
    void aDoseThatTookProtectsAtEveryCheckAndOneThatDidNotNever() {
        Vaccine vaccine = TestModels.vaccine("flu-shot", 50, this.flu);
        this.testState.diseaseManager().diseaseRegistry().register(this.flu);
        this.testState.diseaseManager().vaccineRegistry().register(vaccine);
        int tookFor = 0;
        int didNotTakeFor = 0;
        while (tookFor < 3 || didNotTakeFor < 3) {
            OnlinePlayer player = this.testState.createOnlinePlayer();
            VaccineRecord dose = dose(Instant.now().plusSeconds(3600));
            player.getPlayerData().addVaccine(dose);
            if (vaccine.doseTook(player.getPlayer().getUniqueId(), dose)) {
                tookFor++;
                Assertions.assertEquals(0, vulnerableChecks(player));
            } else {
                didNotTakeFor++;
                Assertions.assertEquals(200, vulnerableChecks(player));
            }
        }
    }
}
