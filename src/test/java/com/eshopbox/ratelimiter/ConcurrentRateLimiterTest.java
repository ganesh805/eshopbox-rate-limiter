package com.eshopbox.ratelimiter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConcurrentRateLimiterTest {
    @Test
    void concurrentRequestsNeverExceedLimit() throws Exception {
        RateLimiter limiter = new FixedWindowRateLimiter(10, () -> 0L);
        assertEquals(10, sendConcurrentRequests(limiter));
        assertEquals(0, sendConcurrentRequests(limiter));
    }

    @Test
    void concurrentRequestsAfterResetRespectLimit() throws Exception {
        AtomicLong time = new AtomicLong();
        RateLimiter limiter = new FixedWindowRateLimiter(5, time::get);
        assertEquals(5, sendConcurrentRequests(limiter));
        time.set(1_000_000_000L);
        assertEquals(5, sendConcurrentRequests(limiter));
    }

    private int sendConcurrentRequests(RateLimiter limiter) throws Exception {
        int threadCount = 16;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    int allowed = 0;
                    for (int j = 0; j < 20; j++) {
                        if (limiter.allowRequest()) {
                            allowed++;
                        }
                    }
                    return allowed;
                }));
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            int total = 0;
            for (int i = 0; i < results.size(); i++) {
                total += results.get(i).get(5, TimeUnit.SECONDS);
            }
            return total;
        } finally {
            start.countDown();
            executor.shutdownNow();
        }
    }
}
