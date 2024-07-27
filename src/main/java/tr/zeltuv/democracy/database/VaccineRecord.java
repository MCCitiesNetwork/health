package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.time.Instant;

public record VaccineRecord(@Nonnull String vaccineId, @Nonnull Instant protectionExpiry) {
}
