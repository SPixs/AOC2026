package aoc2026.utils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.*;

/**
 * Utilitaires de mémoïsation pour les calculs récursifs.
 * Les caches ne passent pas par computeIfAbsent : une fonction mémoïsée peut donc s'appeler
 * elle-même (HashMap lèverait ConcurrentModificationException, ConcurrentHashMap
 * IllegalStateException "Recursive update").
 */
public class Memo {

    /**
     * Mémoïse une fonction à un argument.
     */
    public static <T, R> Function<T, R> memoize(Function<T, R> function) {
        Map<T, R> cache = new HashMap<>();
        return input -> computeWithMemo(input, cache, function);
    }

    /**
     * Mémoïse une fonction à un argument (thread-safe ; une valeur peut être calculée
     * deux fois en cas de course, le résultat reste le même). Les résultats null ne sont pas mis en cache.
     */
    public static <T, R> Function<T, R> memoizeConcurrent(Function<T, R> function) {
        Map<T, R> cache = new ConcurrentHashMap<>();
        return input -> {
            R cached = cache.get(input);
            if (cached != null) return cached;
            R result = function.apply(input);
            if (result != null) cache.putIfAbsent(input, result);
            return result;
        };
    }

    /**
     * Mémoïse une BiFunction.
     */
    public static <T, U, R> BiFunction<T, U, R> memoize(BiFunction<T, U, R> function) {
        Map<Pair<T, U>, R> cache = new HashMap<>();
        return (t, u) -> computeWithMemo(new Pair<>(t, u), cache, p -> function.apply(p.first, p.second));
    }

    /**
     * Mémoïse une fonction récursive (passe le cache en paramètre).
     */
    public static <T, R> R computeWithMemo(T input, Map<T, R> cache, Function<T, R> compute) {
        if (cache.containsKey(input)) {
            return cache.get(input);
        }
        R result = compute.apply(input);
        cache.put(input, result);
        return result;
    }

    /**
     * Cache manuel réutilisable.
     */
    public static class MemoCache<K, V> {
        private final Map<K, V> cache = new HashMap<>();

        public V get(K key, Supplier<V> compute) {
            return computeWithMemo(key, cache, k -> compute.get());
        }

        public V get(K key, Function<K, V> compute) {
            return computeWithMemo(key, cache, compute);
        }

        public void put(K key, V value) {
            cache.put(key, value);
        }

        public boolean contains(K key) {
            return cache.containsKey(key);
        }

        public void clear() {
            cache.clear();
        }

        public int size() {
            return cache.size();
        }
    }

    /**
     * Paire générique pour clés de cache.
     */
    public record Pair<A, B>(A first, B second) {}

    /**
     * Triple générique pour clés de cache.
     */
    public record Triple<A, B, C>(A first, B second, C third) {}
}
