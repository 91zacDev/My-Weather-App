package com.example.weather.util;

import org.junit.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class TimedCacheTest {

    @Test
    public void putThenGetBeforeExpiry_returnsValue() {
        long[] now = {1_000L};
        TimedCache<String, String> cache = new TimedCache<>(Duration.ofSeconds(10), () -> now[0]);

        cache.put("k", "v");
        assertEquals("v", cache.getIfPresent("k"));

        now[0] += 9_999L;
        assertEquals("v", cache.getIfPresent("k"));
    }

    @Test
    public void getAfterExpiry_returnsNull() {
        long[] now = {1_000L};
        TimedCache<String, String> cache = new TimedCache<>(Duration.ofMillis(10), () -> now[0]);

        cache.put("k", "v");
        now[0] += 10L;

        assertNull(cache.getIfPresent("k"));
    }

    @Test
    public void getOrCompute_cachesAndReusesUntilExpiry() {
        long[] now = {1_000L};
        TimedCache<String, String> cache = new TimedCache<>(Duration.ofSeconds(5), () -> now[0]);

        AtomicInteger calls = new AtomicInteger(0);
        String a1 = cache.getOrCompute("k", () -> {
            calls.incrementAndGet();
            return "a";
        });
        String a2 = cache.getOrCompute("k", () -> {
            calls.incrementAndGet();
            return "b";
        });

        assertEquals("a", a1);
        assertEquals("a", a2);
        assertEquals(1, calls.get());

        now[0] += 5_000L;
        String b = cache.getOrCompute("k", () -> {
            calls.incrementAndGet();
            return "b";
        });

        assertEquals("b", b);
        assertEquals(2, calls.get());
    }
}
