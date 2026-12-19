package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.utils.DatabaseExecutor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

class ReloadPipelineTest {

    private static final Logger LOGGER = Logger.getAnonymousLogger();

    static {
        LOGGER.setLevel(Level.OFF);
    }

    private final Deque<Runnable> mainThread = new ArrayDeque<>();
    private final List<String> applied = new ArrayList<>();

    private final DatabaseExecutor databaseExecutor = new DatabaseExecutor(this.mainThread::add, LOGGER);

    @AfterEach
    void close() {
        this.databaseExecutor.close(Duration.ofSeconds(5));
    }

    /** Finishes the loading, then runs what it left for the main thread. */
    private void tick() {
        this.databaseExecutor.run(() -> { }, "").join();
        while (!this.mainThread.isEmpty()) {
            this.mainThread.poll().run();
        }
    }

    @Test
    void theFutureCompletesOnlyAfterApplying() {
        ReloadPipeline<String> pipeline = new ReloadPipeline<>(() -> "new", this.applied::add,
                this.databaseExecutor);

        CompletableFuture<Void> reload = pipeline.run();
        Assertions.assertFalse(reload.isDone());
        tick();

        Assertions.assertEquals(List.of("new"), this.applied);
        Assertions.assertDoesNotThrow(reload::join);
    }

    @Test
    void aFailedLoadAppliesNothing() {
        ReloadPipeline<String> pipeline = new ReloadPipeline<>(() -> {
            throw new IOException("bad file");
        }, this.applied::add, this.databaseExecutor);

        CompletableFuture<Void> reload = pipeline.run();
        tick();

        Assertions.assertTrue(reload.isCompletedExceptionally());
        Assertions.assertTrue(this.applied.isEmpty());
    }

    @Test
    void aFailedApplyFailsTheFuture() {
        ReloadPipeline<String> pipeline = new ReloadPipeline<>(() -> "new", state -> {
            throw new IllegalStateException("cannot apply");
        }, this.databaseExecutor);

        CompletableFuture<Void> reload = pipeline.run();
        tick();

        Assertions.assertTrue(reload.isCompletedExceptionally());
    }

    @Test
    void aSecondReloadJoinsTheOneInProgress() {
        ReloadPipeline<String> pipeline = new ReloadPipeline<>(() -> "new", this.applied::add,
                this.databaseExecutor);

        Assertions.assertSame(pipeline.run(), pipeline.run());
        tick();

        Assertions.assertEquals(List.of("new"), this.applied);
    }

    @Test
    void aReloadCanRunAgainAfterAFailure() {
        Deque<String> files = new ArrayDeque<>(List.of("broken", "fixed"));
        ReloadPipeline<String> pipeline = new ReloadPipeline<>(() -> {
            String content = files.poll();
            if ("broken".equals(content)) {
                throw new IOException(content);
            }
            return content;
        }, this.applied::add, this.databaseExecutor);

        CompletableFuture<Void> first = pipeline.run();
        tick();
        Assertions.assertTrue(first.isCompletedExceptionally());
        CompletableFuture<Void> second = pipeline.run();
        tick();

        Assertions.assertDoesNotThrow(second::join);
        Assertions.assertEquals(List.of("fixed"), this.applied);
    }
}
