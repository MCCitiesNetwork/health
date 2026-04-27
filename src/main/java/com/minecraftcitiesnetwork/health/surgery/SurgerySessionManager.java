package com.minecraftcitiesnetwork.health.surgery;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks active surgery sessions by patient UUID, with a reverse index by surgeon so the
 * interaction/damage/move listeners can resolve a session from either side. All access happens
 * on the Bukkit main thread (event listeners + scheduled main-thread tasks), so no
 * synchronization is needed.
 */
public class SurgerySessionManager {

    private final Map<UUID, SurgerySession> byPatient = new HashMap<>();
    private final Map<UUID, UUID> surgeonToPatient = new HashMap<>();

    /**
     * @return {@code true} on success, {@code false} if either party already has an active session.
     */
    public boolean start(@Nonnull SurgerySession session) {
        if (this.byPatient.containsKey(session.patientUuid())
                || this.surgeonToPatient.containsKey(session.surgeonUuid())) {
            return false;
        }
        this.byPatient.put(session.patientUuid(), session);
        this.surgeonToPatient.put(session.surgeonUuid(), session.patientUuid());
        return true;
    }

    @Nullable
    public SurgerySession byPatient(@Nonnull UUID patientUuid) {
        return this.byPatient.get(patientUuid);
    }

    @Nullable
    public SurgerySession bySurgeon(@Nonnull UUID surgeonUuid) {
        UUID patientUuid = this.surgeonToPatient.get(surgeonUuid);
        if (patientUuid == null) {
            return null;
        }
        return this.byPatient.get(patientUuid);
    }

    /**
     * @return the removed session, or {@code null} if no session was active for this patient.
     */
    @Nullable
    public SurgerySession end(@Nonnull UUID patientUuid) {
        SurgerySession session = this.byPatient.remove(patientUuid);
        if (session != null) {
            this.surgeonToPatient.remove(session.surgeonUuid());
            session.cancelTasks();
        }
        return session;
    }

    @Nonnull
    public Collection<SurgerySession> activeSessions() {
        return Collections.unmodifiableCollection(this.byPatient.values());
    }
}
