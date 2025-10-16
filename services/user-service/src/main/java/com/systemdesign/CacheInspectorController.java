package com.systemdesign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentMap;

@RestController
@RequestMapping("/api/cache")
public class CacheInspectorController {

    @Autowired
    private CacheManager cacheManager;

    /**
     * Get all cache names
     */
    @GetMapping("/names")
    public Set<String> getCacheNames() {
        return new HashSet<>(cacheManager.getCacheNames());
    }

    /**
     * Get all keys in a specific cache
     */
    @GetMapping("/{cacheName}/keys")
    public Set<Object> getCacheKeys(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache instanceof ConcurrentMapCache) {
            ConcurrentMapCache mapCache = (ConcurrentMapCache) cache;
            ConcurrentMap<Object, Object> nativeCache = mapCache.getNativeCache();
            return nativeCache.keySet();
        }
        return Collections.emptySet();
    }

    /**
     * Get a specific value from cache
     */
    @GetMapping("/{cacheName}/get/{key}")
    public Object getCacheValue(@PathVariable String cacheName, @PathVariable String key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            Cache.ValueWrapper valueWrapper = cache.get(key);
            return valueWrapper != null ? valueWrapper.get() : null;
        }
        return null;
    }

    /**
     * Get all contents of a cache
     */
    @GetMapping("/{cacheName}/all")
    public Map<Object, Object> getAllCacheContents(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        Map<Object, Object> contents = new HashMap<>();
        
        if (cache instanceof ConcurrentMapCache) {
            ConcurrentMapCache mapCache = (ConcurrentMapCache) cache;
            ConcurrentMap<Object, Object> nativeCache = mapCache.getNativeCache();
            contents.putAll(nativeCache);
        }
        return contents;
    }

    /**
     * Get cache statistics
     */
    @GetMapping("/{cacheName}/stats")
    public Map<String, Object> getCacheStats(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        Map<String, Object> stats = new HashMap<>();
        
        if (cache instanceof ConcurrentMapCache) {
            ConcurrentMapCache mapCache = (ConcurrentMapCache) cache;
            ConcurrentMap<Object, Object> nativeCache = mapCache.getNativeCache();
            
            stats.put("cacheName", cacheName);
            stats.put("size", nativeCache.size());
            stats.put("keys", nativeCache.keySet());
            stats.put("isEmpty", nativeCache.isEmpty());
        }
        
        return stats;
    }

    /**
     * Clear a specific cache
     */
    @DeleteMapping("/{cacheName}/clear")
    public Map<String, String> clearCache(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        Map<String, String> result = new HashMap<>();
        
        if (cache != null) {
            cache.clear();
            result.put("status", "success");
            result.put("message", "Cache '" + cacheName + "' cleared successfully");
        } else {
            result.put("status", "error");
            result.put("message", "Cache '" + cacheName + "' not found");
        }
        
        return result;
    }

    /**
     * Clear all caches
     */
    @DeleteMapping("/clear-all")
    public Map<String, String> clearAllCaches() {
        Collection<String> cacheNames = cacheManager.getCacheNames();
        for (String cacheName : cacheNames) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "All caches cleared successfully");
        result.put("clearedCaches", String.join(", ", cacheNames));
        
        return result;
    }

    /**
     * Get cache overview
     */
    @GetMapping("/overview")
    public Map<String, Object> getCacheOverview() {
        Map<String, Object> overview = new HashMap<>();
        Collection<String> cacheNames = cacheManager.getCacheNames();
        
        overview.put("totalCaches", cacheNames.size());
        overview.put("cacheNames", cacheNames);
        
        Map<String, Integer> cacheSizes = new HashMap<>();
        for (String cacheName : cacheNames) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache instanceof ConcurrentMapCache) {
                ConcurrentMapCache mapCache = (ConcurrentMapCache) cache;
                cacheSizes.put(cacheName, mapCache.getNativeCache().size());
            }
        }
        overview.put("cacheSizes", cacheSizes);
        
        return overview;
    }

    /**
     * Manually put data into cache (for testing)
     */
    @PostMapping("/{cacheName}/put")
    public Map<String, String> putIntoCache(
            @PathVariable String cacheName, 
            @RequestParam String key, 
            @RequestBody Object value) {
        
        Cache cache = cacheManager.getCache(cacheName);
        Map<String, String> result = new HashMap<>();
        
        if (cache != null) {
            cache.put(key, value);
            result.put("status", "success");
            result.put("message", "Value stored in cache '" + cacheName + "' with key '" + key + "'");
        } else {
            result.put("status", "error");
            result.put("message", "Cache '" + cacheName + "' not found");
        }
        
        return result;
    }

    /**
     * Remove specific entry from cache
     */
    @DeleteMapping("/{cacheName}/evict/{key}")
    public Map<String, String> evictFromCache(@PathVariable String cacheName, @PathVariable String key) {
        Cache cache = cacheManager.getCache(cacheName);
        Map<String, String> result = new HashMap<>();
        
        if (cache != null) {
            cache.evict(key);
            result.put("status", "success");
            result.put("message", "Key '" + key + "' evicted from cache '" + cacheName + "'");
        } else {
            result.put("status", "error");
            result.put("message", "Cache '" + cacheName + "' not found");
        }
        
        return result;
    }
}