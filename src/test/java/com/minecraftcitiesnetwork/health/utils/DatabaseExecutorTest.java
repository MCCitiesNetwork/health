package com.minecraftcitiesnetwork.health.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

class DatabaseExecutorTest {

    private DatabaseExecutor executor;

    @BeforeEach
    void init() {
        this.executor = new DatabaseExecutor(Logger.getLogger("test"));
    }

    @AfterEach
    void teardown() {
        this.executor.close(Duration.ofSeconds(5));
    }

    @Test
    void workRunsInSubmissionOrder() {
        List<String> ran = new CopyOnWriteArrayList<>();
        CompletableFuture<Void> save = CompletableFuture.runAsync(() -> {
            pause();
            ran.add("save");
        }, this.executor);
        CompletableFuture<Void> load = CompletableFuture.runAsync(() -> {
            ran.add("load");
        }, this.executor);

        CompletableFuture.allOf(save, load).join();

        Assertions.assertEquals(List.of("save", "load"), ran);
    }

    @Test
    void aFailureWhileApplyingWhatWasReadIsLogged() {
        List<String> logged = new CopyOnWriteArrayList<>();
        Logger logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.setFilter(record -> logged.add(record.getMessage()));
        DatabaseExecutor logging = new DatabaseExecutor(logger);

        CompletableFuture<Void> load = logging.load(() -> "read", read -> {
            throw new IllegalStateException(read);
        }, Runnable::run, "could not apply");

        Assertions.assertThrows(CompletionException.class, load::join);
        Assertions.assertEquals(List.of("could not apply"), logged);
        logging.close(Duration.ofSeconds(5));
    }

    @Test
    void closeWaitsForQueuedWork() {
        List<String> ran = new CopyOnWriteArrayList<>();
        CompletableFuture.runAsync(() -> {
            pause();
            ran.add("first");
        }, this.executor);
        CompletableFuture.runAsync(() -> {
            ran.add("second");
        }, this.executor);

        Assertions.assertTrue(this.executor.close(Duration.ofSeconds(5)));
        Assertions.assertEquals(List.of("first", "second"), ran);
    }

    @Test
    void closeInterruptsWorkThatOutlivesTheTimeout() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        CompletableFuture.runAsync(() -> {
            started.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException ex) {
                interrupted.countDown();
            }
        }, this.executor);
        Assertions.assertTrue(started.await(5, TimeUnit.SECONDS));

        Assertions.assertFalse(this.executor.close(Duration.ofMillis(100)));
        Assertions.assertTrue(interrupted.await(5, TimeUnit.SECONDS));
    }

    private static void pause() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
