package com.minecraftcitiesnetwork.health.surgery;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

class SurgerySessionManagerTest {

    private SurgerySessionManager manager;
    private UUID surgeon;
    private UUID patient;
    private UUID otherSurgeon;
    private UUID otherPatient;

    @BeforeEach
    void setUp() {
        this.manager = new SurgerySessionManager();
        this.surgeon = UUID.randomUUID();
        this.patient = UUID.randomUUID();
        this.otherSurgeon = UUID.randomUUID();
        this.otherPatient = UUID.randomUUID();
    }

    @Test
    void startReturnsTrueOnFirstStart() {
        Assertions.assertTrue(this.manager.start(session(this.surgeon, this.patient)));
    }

    @Test
    void startReturnsFalseWhenPatientAlreadyHasSession() {
        this.manager.start(session(this.surgeon, this.patient));
        Assertions.assertFalse(this.manager.start(session(this.otherSurgeon, this.patient)));
    }

    @Test
    void startReturnsFalseWhenSurgeonAlreadyHasSession() {
        this.manager.start(session(this.surgeon, this.patient));
        Assertions.assertFalse(this.manager.start(session(this.surgeon, this.otherPatient)));
    }

    @Test
    void byPatientAndBySurgeonResolveSameSession() {
        SurgerySession session = session(this.surgeon, this.patient);
        this.manager.start(session);
        Assertions.assertSame(session, this.manager.byPatient(this.patient));
        Assertions.assertSame(session, this.manager.bySurgeon(this.surgeon));
    }

    @Test
    void bySurgeonReturnsNullWhenNoSession() {
        Assertions.assertNull(this.manager.bySurgeon(this.surgeon));
    }

    @Test
    void endClearsBothIndices() {
        SurgerySession session = session(this.surgeon, this.patient);
        this.manager.start(session);
        SurgerySession ended = this.manager.end(this.patient);
        Assertions.assertSame(session, ended);
        Assertions.assertNull(this.manager.byPatient(this.patient));
        Assertions.assertNull(this.manager.bySurgeon(this.surgeon));
    }

    @Test
    void endReturnsNullWhenNoSession() {
        Assertions.assertNull(this.manager.end(this.patient));
    }

    @Test
    void startAfterEndReusesParties() {
        this.manager.start(session(this.surgeon, this.patient));
        this.manager.end(this.patient);
        Assertions.assertTrue(this.manager.start(session(this.surgeon, this.patient)));
    }

    @Test
    void activeSessionsExposesAllRunning() {
        this.manager.start(session(this.surgeon, this.patient));
        this.manager.start(session(this.otherSurgeon, this.otherPatient));
        Assertions.assertEquals(2, this.manager.activeSessions().size());
    }

    @Test
    void activeSessionsCollectionIsUnmodifiable() {
        this.manager.start(session(this.surgeon, this.patient));
        Assertions.assertThrows(UnsupportedOperationException.class,
                () -> this.manager.activeSessions().clear());
    }

    private static SurgerySession session(UUID surgeon, UUID patient) {
        Instant now = Instant.now();
        return new SurgerySession("test-procedure", surgeon, patient, now, now.plusSeconds(120), false);
    }
}
