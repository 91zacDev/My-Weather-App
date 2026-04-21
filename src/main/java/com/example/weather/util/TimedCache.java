package com.example.weather.util;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

public class TimedCache<K, V> {

    private final Duration ttl;
    private final LongSupplier nowMillis;
    private final ConcurrentMap<K, CacheEntry<V>> cache = new ConcurrentHashMap<>();

    public TimedCache(Duration ttl) {
        this(ttl, System::currentTimeMillis);
    }

    public TimedCache(Duration ttl, LongSupplier nowMillis) {
        this.ttl = Objects.requireNonNull(ttl, "ttl");
        if (ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        this.nowMillis = Objects.requireNonNull(nowMillis, "nowMillis");
    }

    public V getIfPresent(K key) {
        CacheEntry<V> entry = cache.get(key);
        if (entry == null) {
            return null;
        }
        if (isExpired(entry, nowMillis.getAsLong())) {
            cache.remove(key, entry);
            return null;
        }
        return entry.value;
    }

    public void put(K key, V value) {
        long now = nowMillis.getAsLong();
        cache.put(key, new CacheEntry<>(value, expiresAt(now)));
    }

    public V getOrCompute(K key, Supplier<V> loader) {
        Objects.requireNonNull(loader, "loader");
        long now = nowMillis.getAsLong();

        CacheEntry<V> entry = cache.compute(key, (k, existing) -> {
            long currentNow = nowMillis.getAsLong();
            if (existing != null && !isExpired(existing, currentNow)) {
                return existing;
            }
            V value = loader.get();
            return new CacheEntry<>(value, expiresAt(currentNow));
        });

        if (entry == null) {
            return null;
        }
        if (isExpired(entry, now)) {
            cache.remove(key, entry);
            return null;
        }
        return entry.value;
    }

    public void invalidate(K key) {
        cache.remove(key);
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }

    public void cleanup() {
        long now = nowMillis.getAsLong();
        for (K key : cache.keySet()) {
            CacheEntry<V> entry = cache.get(key);
            if (entry != null && isExpired(entry, now)) {
                cache.remove(key, entry);
            }
        }
    }

    private long expiresAt(long now) {
        return now + ttl.toMillis();
    }

    private boolean isExpired(CacheEntry<V> entry, long now) {
        return now >= entry.expiresAtMillis;
    }

    private static final class CacheEntry<V> {
        private final V value;
        private final long expiresAtMillis;

        private CacheEntry(V value, long expiresAtMillis) {
            this.value = value;
            this.expiresAtMillis = expiresAtMillis;
        }
    }
}
