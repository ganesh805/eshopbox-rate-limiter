# Rate Limiter

This project implements a thread-safe rate limiter using Java. It limits the number of requests allowed within a one-second time window. The maximum number of requests can be configured when creating the rate limiter object.

## Approach

I used the Fixed Window Counter algorithm. The rate limiter maintains a request count and the starting time of the current window.

When a request arrives, it checks whether one second has passed. If a new window has started, the request count is reset. If the count is below the configured limit, the request is allowed and the count is increased. Otherwise, the method returns false.

## Thread Safety

I used the synchronized keyword on the allowRequest() method to prevent multiple threads from modifying the request count at the same time.

This allows only one thread at a time to execute the method on the shared rate limiter object. It prevents race conditions during the counter reset, limit check and counter increment.

## Testing

I used JUnit to test the request limit, invalid inputs, counter reset and concurrent requests.

All 9 test cases passed, and the Maven build was successful.

## How to Run

Requirements: Java 21 and Maven.

Run the tests:

`mvn clean test`

Build the project:

`mvn clean package`

Run the application:

`java -cp target/classes com.eshopbox.ratelimiter.Main`

## Limitations and Assumptions

I assumed that the request limit applies to fixed one-second windows. Requests arriving near the boundary of two windows may exceed the limit within a rolling one-second interval.

A sliding window algorithm can be used if a strict rolling time limit is required.