package com.trackit.dao;

import com.trackit.exception.DataPersistenceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DatabaseManager Thread Safety & Concurrency Stress Tests (REQ-QA-03)")
class DatabaseManagerTest {

    private DatabaseManager dbManager;

    @BeforeEach
    void setUp() {
        dbManager = DatabaseManager.getInstance();
        dbManager.clearCache();
    }

    @AfterEach
    void tearDown() {
        for (int i = 0; i < 20; i++) {
            dbManager.deleteData("test_concurrent_key_" + i);
        }
        dbManager.deleteData("test_disk_reload_key");
        dbManager.deleteData("test_shared_key");
        dbManager.deleteData("test_corrupt_recovery_key");
        dbManager.deleteData("test_unserializable_key");
        dbManager.deleteData("test_post_error_key");
        dbManager.deleteData("test_barrier_key");
        dbManager.clearCache();
    }

    @Test
    @DisplayName("Should reject malicious keys attempting directory traversal")
    void testPreventDirectoryTraversalKeys() {
        assertThrows(IllegalArgumentException.class, () -> dbManager.saveData("../malicious", "exploit"));
        assertThrows(IllegalArgumentException.class, () -> dbManager.saveData("sub/folder/key", "data"));
        assertThrows(IllegalArgumentException.class, () -> dbManager.loadData("..\\windows_traversal", String.class));
    }

    @Test
    @DisplayName("Should safely handle null and empty keys in dataExists and deleteData")
    void testNullAndEmptyKeyHandling() {
        assertFalse(dbManager.dataExists(null));
        assertFalse(dbManager.dataExists(""));
        assertFalse(dbManager.dataExists("   "));

        assertDoesNotThrow(() -> dbManager.deleteData(null));
        assertDoesNotThrow(() -> dbManager.deleteData(""));
        assertDoesNotThrow(() -> dbManager.deleteData("   "));

        assertNull(dbManager.loadData(null, String.class));
        assertNull(dbManager.loadData("", String.class));
        assertNull(dbManager.loadData("   ", String.class));
    }

    @Test
    @DisplayName("Should maintain Singleton invariant across multiple concurrent threads")
    void testSingletonInstanceAcrossConcurrentThreads() throws InterruptedException, ExecutionException {
        final int THREADS = 16;
        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        CountDownLatch startLatch = new CountDownLatch(1);
        Future<?>[] futures = new Future<?>[THREADS];

        for (int i = 0; i < THREADS; i++) {
            futures[i] = executor.submit(() -> {
                try {
                    startLatch.await(); // Simultaneous execution
                    DatabaseManager instance = DatabaseManager.getInstance();
                    assertSame(dbManager, instance, "Every thread must receive the exact same singleton instance");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        startLatch.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        executor.shutdown();
    }

    @Test
    @DisplayName("Should support 15+ concurrent threads performing read/write I/O without data corruption")
    void testConcurrentReadWriteOperations() throws InterruptedException {
        final int THREAD_COUNT = 15;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch latch = new CountDownLatch(THREAD_COUNT);
        AtomicInteger successCounter = new AtomicInteger(0);

        for (int i = 0; i < THREAD_COUNT; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    String testKey = "test_concurrent_key_" + id;
                    String testData = "Payload_Data_" + id;
                    dbManager.saveData(testKey, testData);
                    String retrieved = dbManager.loadData(testKey, String.class);
                    if (testData.equals(retrieved)) {
                        successCounter.incrementAndGet();
                    }
                    dbManager.deleteData(testKey);
                } finally {
                    latch.countDown();
                }
            });
        }

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(completed, "All concurrent tasks should complete within timeout");
        assertEquals(THREAD_COUNT, successCounter.get(), "All concurrent thread operations must succeed");
    }

    @Test
    @DisplayName("Should safely handle concurrent reads and writes to a shared key using ReentrantReadWriteLock")
    void testConcurrentSharedKeyAccess() throws InterruptedException {
        final int READERS = 10;
        final int WRITERS = 5;
        final String sharedKey = "test_shared_key";
        dbManager.saveData(sharedKey, "InitialValue");

        ExecutorService executor = Executors.newFixedThreadPool(READERS + WRITERS);
        CountDownLatch latch = new CountDownLatch(READERS + WRITERS);
        AtomicInteger readCount = new AtomicInteger(0);

        // Writers
        for (int i = 0; i < WRITERS; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    dbManager.saveData(sharedKey, "UpdatedValue_" + id);
                } finally {
                    latch.countDown();
                }
            });
        }

        // Concurrent Readers
        for (int i = 0; i < READERS; i++) {
            executor.submit(() -> {
                try {
                    String val = dbManager.loadData(sharedKey, String.class);
                    if (val != null && val.startsWith("Update") || "InitialValue".equals(val)) {
                        readCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(completed, "Shared key concurrent operations should complete without deadlock");
        assertEquals(READERS, readCount.get(), "All concurrent readers must read valid consistent data");
    }

    @Test
    @DisplayName("Should persist data to disk file and reload after cache eviction")
    void testDiskSerializationAndReload() {
        String key = "test_disk_reload_key";
        String payload = "Persistent disk object payload";

        dbManager.saveData(key, payload);

        // Clear in-memory cache to force disk load
        dbManager.clearCache();

        String reloaded = dbManager.loadData(key, String.class);
        assertEquals(payload, reloaded, "Data must be loaded accurately from serialized disk file");
        assertTrue(dbManager.dataExists(key), "dataExists should return true for persisted disk file");
    }

    @Test
    @DisplayName("Should recover gracefully from malformed disk stream without leaking locks")
    void testCorruptedDiskStreamRecoveryWithoutLockLeak() throws Exception {
        String corruptKey = "test_corrupt_recovery_key";
        java.io.File corruptFile = new java.io.File("data/" + corruptKey + ".dat");
        if (corruptFile.getParentFile() != null) {
            corruptFile.getParentFile().mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(corruptFile)) {
            fos.write("CORRUPT_BINARY_STREAM_HEADER".getBytes(StandardCharsets.UTF_8));
        }

        dbManager.clearCache();
        String loaded = assertDoesNotThrow(() -> dbManager.loadData(corruptKey, String.class));
        assertNull(loaded, "Malformed disk stream must fail gracefully by returning null");

        // Verify read/write locks were cleanly released and persistence stays operational
        dbManager.saveData("test_post_error_key", "HealthyValue");
        assertEquals("HealthyValue", dbManager.loadData("test_post_error_key", String.class));
    }

    @Test
    @DisplayName("Should release writeLock in finally block when persistence serialization throws")
    void testWriteLockReleasedAfterSerializationFailure() throws Exception {
        // Non-serializable object triggers DataPersistenceException while holding writeLock
        Object nonSerializable = new Object();
        assertThrows(DataPersistenceException.class,
                () -> dbManager.saveData("test_unserializable_key", nonSerializable));

        // Another thread must acquire writeLock and readLock immediately without deadlock
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<String> future = executor.submit(() -> {
                dbManager.saveData("test_post_error_key", "PostFailureWrite");
                return dbManager.loadData("test_post_error_key", String.class);
            });
            assertEquals("PostFailureWrite", future.get(3, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Should isolate concurrent barrier writers and readers without lost updates or deadlocks")
    void testBarrierSynchronizedReadWriteContention() throws Exception {
        final int WRITERS = 8;
        final int READERS = 8;
        final int TOTAL = WRITERS + READERS;
        final String barrierKey = "test_barrier_key";
        dbManager.saveData(barrierKey, "SeedValue");

        CyclicBarrier startBarrier = new CyclicBarrier(TOTAL);
        ExecutorService executor = Executors.newFixedThreadPool(TOTAL);
        AtomicInteger successfulOps = new AtomicInteger(0);
        java.util.List<Future<?>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < WRITERS; i++) {
            final int id = i;
            futures.add(executor.submit(() -> {
                try {
                    startBarrier.await(5, TimeUnit.SECONDS);
                    dbManager.saveData(barrierKey, "BarrierWrite_" + id);
                    successfulOps.incrementAndGet();
                } catch (Exception e) {
                    fail("Concurrent writer threw unexpected exception: " + e.getMessage());
                }
            }));
        }

        for (int i = 0; i < READERS; i++) {
            futures.add(executor.submit(() -> {
                try {
                    startBarrier.await(5, TimeUnit.SECONDS);
                    String val = dbManager.loadData(barrierKey, String.class);
                    assertNotNull(val, "Concurrent barrier read must never observe null state");
                    assertTrue("SeedValue".equals(val) || val.startsWith("BarrierWrite_"));
                    successfulOps.incrementAndGet();
                } catch (Exception e) {
                    fail("Concurrent reader threw unexpected exception: " + e.getMessage());
                }
            }));
        }

        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        executor.shutdown();
        assertEquals(TOTAL, successfulOps.get(), "All 16 barrier-synchronized threads must succeed");
    }
}
