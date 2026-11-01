package com.minecraftcitiesnetwork.health.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Fired after a treatment cures at least one disease. A misdiagnosis doesn't fire it. Carries the treatment's ID
 * rather than the treatment, so listening plugins need none of Health's internal types.
 */
public final class TreatmentCuredEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player treater;
    private final Player patient;
    private final String treatmentId;

    public TreatmentCuredEvent(@NotNull Player treater, @NotNull Player patient, @NotNull String treatmentId) {
        this.treater = treater;
        this.patient = patient;
        this.treatmentId = treatmentId;
    }

    public @NotNull Player getTreater() {
        return this.treater;
    }

    public @NotNull Player getPatient() {
        return this.patient;
    }

    public @NotNull String getTreatmentId() {
        return this.treatmentId;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
