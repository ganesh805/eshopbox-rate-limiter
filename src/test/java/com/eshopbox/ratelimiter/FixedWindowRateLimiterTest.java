package com.eshopbox.ratelimiter;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FixedWindowRateLimiterTest {
    private final AtomicLong time = new AtomicLong();
    private final RateLimiter limiter = new FixedWindowRateLimiter(3, time::get);

    @Test
    void allowsFirstRequest() {
        assertTrue(limiter.allowRequest());
    }

    @Test
    void allowsExactlyTheLimit() {
        for (int i = 0; i < 3; i++) {
            assertTrue(limiter.allowRequest());
        }
        assertFalse(limiter.allowRequest());
        assertFalse(limiter.allowRequest());
    }

    @Test
    void resetsAtWindowBoundary() {
        for (int i = 0; i < 3; i++) {
            assertTrue(limiter.allowRequest());
        }
        time.set(999_999_999L);
        assertFalse(limiter.allowRequest());
        time.incrementAndGet();
        for (int i = 0; i < 3; i++) {
            assertTrue(limiter.allowRequest());
        }
        assertFalse(limiter.allowRequest());
    }

    @Test
    void resetsAfterSeveralIdleWindows() {
        assertTrue(limiter.allowRequest());
        time.set(5_500_000_000L);
        for (int i = 0; i < 3; i++) {
            assertTrue(limiter.allowRequest());
        }
        assertFalse(limiter.allowRequest());
        time.set(6_000_000_000L);
        assertTrue(limiter.allowRequest());
    }

    @Test
    void supportsLimitOfOne() {
        RateLimiter single = new FixedWindowRateLimiter(1, time::get);
        assertTrue(single.allowRequest());
        assertFalse(single.allowRequest());
    }

    @Test
    void rejectsInvalidLimits() {
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowRateLimiter(0));
        assertThrows(IllegalArgumentException.class, () -> new FixedWindowRateLimiter(-1));
    }

    @Test
    void instancesHaveIndependentCounts() {
        RateLimiter first = new FixedWindowRateLimiter(1, time::get);
        RateLimiter second = new FixedWindowRateLimiter(1, time::get);
        assertTrue(first.allowRequest());
        assertTrue(second.allowRequest());
        assertFalse(first.allowRequest());
        assertFalse(second.allowRequest());
    }
}
