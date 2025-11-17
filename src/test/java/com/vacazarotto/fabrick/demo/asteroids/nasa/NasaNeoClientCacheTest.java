package com.vacazarotto.fabrick.demo.asteroids.nasa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class NasaNeoClientCacheTest {

    @TestConfiguration
    static class CacheTestConfig {
        @Bean
        @Primary
        CounterService counterService() {
            return new CounterService();
        }
    }

    static class CounterService {
        private final AtomicInteger calls = new AtomicInteger(0);

        @Cacheable(cacheNames = "counter", key = "#id")
        public Mono<Integer> getValue(String id) {
            // increments every time the method is actually invoked
            int value = calls.incrementAndGet();
            return Mono.just(value);
        }

        int getCallCount() {
            return calls.get();
        }
    }

    @Autowired
    private CounterService counterService;

    @Test
    void cacheIsUsedForSameKey() {
        String id = "123";

        // First call: should invoke the method and increment the counter
        StepVerifier.create(counterService.getValue(id))
                .assertNext(v -> assertThat(v).isEqualTo(1))
                .verifyComplete();

        // Second call with same id: should return cached value, not increment counter
        StepVerifier.create(counterService.getValue(id))
                .assertNext(v -> assertThat(v).isEqualTo(1))
                .verifyComplete();

        // Ensure underlying method was called only once
        assertThat(counterService.getCallCount()).isEqualTo(1);
    }
}
