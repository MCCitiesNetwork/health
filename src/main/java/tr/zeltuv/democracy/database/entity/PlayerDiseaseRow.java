package tr.zeltuv.democracy.database.entity;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerDiseaseRow(
        @NotNull UUID playerUuid,
        @NotNull String diseaseId,
        @NotNull String symptomId
) {
}
