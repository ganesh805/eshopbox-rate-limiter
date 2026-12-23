package com.eshopbox.ratelimiter;

import java.util.Objects;
import java.util.function.LongSupplier;

public class FixedWindowRateLimiter implements RateLimiter {
    private static final long WINDOW_NANOS = 1_000_000_000L;
    private final int maxRequests;
    private final LongSupplier clock;
    private int requestCount;
    private long windowStartTime;

    public FixedWindowRateLimiter(int maxRequests) {
        this(maxRequests, System::nanoTime);
    }

    // Allows tests to control time without sleeping.
    FixedWindowRateLimiter(int maxRequests, LongSupplier clock) {
        if (maxRequests <= 0) {
            throw new IllegalArgumentException("Request limit must be positive");
        }
        this.maxRequests = maxRequests;
        this.clock = Objects.requireNonNull(clock);
        this.windowStartTime = clock.getAsLong();
    }

    @Override
    public synchronized boolean allowRequest() {
        long currentTime = clock.getAsLong();
        long elapsed = currentTime - windowStartTime;
        if (elapsed >= WINDOW_NANOS) {
            windowStartTime = currentTime - elapsed % WINDOW_NANOS;
            requestCount = 0;
        }
        if (requestCount >= maxRequests) {
            return false;
        }
        requestCount++;
        return true;
    }
}
