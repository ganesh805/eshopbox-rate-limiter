package com.eshopbox.ratelimiter;

public class Main {
    public static void main(String[] args) {
        RateLimiter limiter = new FixedWindowRateLimiter(5);
        for (int i = 1; i <= 8; i++) {
            System.out.println("Request " + i + ": " + limiter.allowRequest());
        }
    }
}
