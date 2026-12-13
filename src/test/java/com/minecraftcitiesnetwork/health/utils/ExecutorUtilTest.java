package com.minecraftcitiesnetwork.health.utils;

import com.minecraftcitiesnetwork.health.TestState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

class ExecutorUtilTest {

    private TestState testState;
    private ExecutorUtil executor;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.executor = this.testState.executorUtil();
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    void workRunsInSubmissionOrder() {
        List<String> ran = new CopyOnWriteArrayList<>();
        CompletableFuture<Void> save = this.executor.runAsync(() -> {
            Thread.sleep(200);
            ran.add("save");
        });
        CompletableFuture<Void> load = this.executor.runAsync(() -> {
            ran.add("load");
        });

        CompletableFuture.allOf(save, load).join();

        Assertions.assertEquals(List.of("save", "load"), ran);
    }

    @Test
    void closeWaitsForQueuedWork() {
        List<String> ran = new CopyOnWriteArrayList<>();
        this.executor.runAsync(() -> {
            Thread.sleep(200);
            ran.add("first");
        });
        this.executor.runAsync(() -> {
            ran.add("second");
        });

        Assertions.assertTrue(this.executor.close(Duration.ofSeconds(5)));
        Assertions.assertEquals(List.of("first", "second"), ran);
    }

    @Test
    void closeInterruptsWorkThatOutlivesTheTimeout() throws InterruptedException {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        this.executor.runAsync(() -> {
            started.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException ex) {
                interrupted.countDown();
            }
        });
        Assertions.assertTrue(started.await(5, TimeUnit.SECONDS));

        Assertions.assertFalse(this.executor.close(Duration.ofMillis(100)));
        Assertions.assertTrue(interrupted.await(5, TimeUnit.SECONDS));
    }
}
