package com.minecraftcitiesnetwork.health.surgery;

import org.bukkit.scheduler.BukkitTask;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Instant;
import java.util.UUID;

/**
 * In-memory state for an active surgery procedure. Keyed in {@code SurgerySessionManager} by
 * patient UUID, with a parallel index by surgeon UUID. Lives only in memory; deliberately not
 * persisted, so a server restart cancels in-progress surgeries.
 */
public class SurgerySession {

    private final String procedureId;
    private final UUID surgeonUuid;
    private final UUID patientUuid;
    private final Instant startedAt;
    private final Instant procedureDeadline;
    private final boolean staleBasinAtStart;

    private int currentStepIndex;
    private Instant stepDeadline;
    private double successChanceMultiplier = 1.0D;

    @Nullable
    private BukkitTask stepDeadlineTask;
    @Nullable
    private BukkitTask procedureDeadlineTask;

    public SurgerySession(
            @Nonnull String procedureId,
            @Nonnull UUID surgeonUuid,
            @Nonnull UUID patientUuid,
            @Nonnull Instant startedAt,
            @Nonnull Instant procedureDeadline,
            boolean staleBasinAtStart
    ) {
        this.procedureId = procedureId;
        this.surgeonUuid = surgeonUuid;
        this.patientUuid = patientUuid;
        this.startedAt = startedAt;
        this.procedureDeadline = procedureDeadline;
        this.staleBasinAtStart = staleBasinAtStart;
    }

    @Nonnull public String procedureId() { return this.procedureId; }
    @Nonnull public UUID surgeonUuid() { return this.surgeonUuid; }
    @Nonnull public UUID patientUuid() { return this.patientUuid; }
    @Nonnull public Instant startedAt() { return this.startedAt; }
    @Nonnull public Instant procedureDeadline() { return this.procedureDeadline; }
    public boolean staleBasinAtStart() { return this.staleBasinAtStart; }

    public int currentStepIndex() { return this.currentStepIndex; }
    public void currentStepIndex(int currentStepIndex) { this.currentStepIndex = currentStepIndex; }

    @Nullable public Instant stepDeadline() { return this.stepDeadline; }
    public void stepDeadline(@Nullable Instant stepDeadline) { this.stepDeadline = stepDeadline; }

    public double successChanceMultiplier() { return this.successChanceMultiplier; }
    public void multiplySuccessChance(double multiplier) {
        this.successChanceMultiplier *= multiplier;
        if (this.successChanceMultiplier < 0.0D) {
            this.successChanceMultiplier = 0.0D;
        }
    }

    @Nullable public BukkitTask stepDeadlineTask() { return this.stepDeadlineTask; }
    public void stepDeadlineTask(@Nullable BukkitTask task) { this.stepDeadlineTask = task; }

    @Nullable public BukkitTask procedureDeadlineTask() { return this.procedureDeadlineTask; }
    public void procedureDeadlineTask(@Nullable BukkitTask task) { this.procedureDeadlineTask = task; }

    public void cancelTasks() {
        if (this.stepDeadlineTask != null && !this.stepDeadlineTask.isCancelled()) {
            this.stepDeadlineTask.cancel();
        }
        this.stepDeadlineTask = null;
        if (this.procedureDeadlineTask != null && !this.procedureDeadlineTask.isCancelled()) {
            this.procedureDeadlineTask.cancel();
        }
        this.procedureDeadlineTask = null;
    }
}
