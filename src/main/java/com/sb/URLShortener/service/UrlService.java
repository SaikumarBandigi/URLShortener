package com.sb.URLShortener.service;

import com.sb.URLShortener.model.UrlMapping;
import com.sb.URLShortener.repository.UrlMappingRepository;
import com.sb.URLShortener.util.Base62;
import org.apache.commons.validator.routines.UrlValidator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class UrlService {

    private final UrlMappingRepository repo;
    private final RedisTemplate<String, String> redis;
    private final SnowflakeIdGenerator idGen;
    private final AnalyticsService analytics;

    private final UrlValidator urlValidator = new UrlValidator(new String[]{"http", "https"});

    // ✅ Use Qualifier to pick the correct Redis bean
    public UrlService(UrlMappingRepository repo, @Qualifier("redisTemplate") RedisTemplate<String, String> redis, AnalyticsService analytics) {
        this.repo = repo;
        this.redis = redis;
        this.analytics = analytics;
        this.idGen = new SnowflakeIdGenerator(1); // Node ID 1 → configure per instance in prod
    }

    @Transactional
    public String   createShortUrl(String longUrl, String customAlias, Instant expiry, String ownerId) {
        // 🧩 Validate URL
        if (!urlValidator.isValid(longUrl)) {
            throw new IllegalArgumentException("Invalid URL: " + longUrl);
        }

        // 🧱 If custom alias provided
        if (customAlias != null && !customAlias.isBlank()) {
            if (repo.existsByAlias(customAlias)) {
                throw new IllegalArgumentException("Alias already exists: " + customAlias);
            }
            UrlMapping mapping = new UrlMapping(customAlias, longUrl, Instant.now(), expiry, ownerId);
            repo.save(mapping);

            // cache for 24 hours
            redis.opsForValue().set(cacheKey(customAlias), longUrl, 24, TimeUnit.HOURS);
            return customAlias;
        }

        // 🧮 Generate alias using Snowflake + Base62
        String alias;
        do {
            long id = idGen.nextId();
            alias = Base62.encode(id);
        } while (repo.existsByAlias(alias));

        UrlMapping mapping = new UrlMapping(alias, longUrl, Instant.now(), expiry, ownerId);
        repo.save(mapping);

        // cache for 24 hours
        redis.opsForValue().set(cacheKey(alias), longUrl, 24, TimeUnit.HOURS);
        return alias;
    }

    public Optional<String> resolve(String alias, String ip, String ua, String country) {
        String key = cacheKey(alias);

        // 🧠 Check Redis cache first
        String longUrl = redis.opsForValue().get(key);
        if (longUrl == null) {
            Optional<UrlMapping> opt = repo.findById(alias);
            if (opt.isEmpty())
                return Optional.empty();

            UrlMapping mapping = opt.get();
            if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(Instant.now())) {
                // expired
                return Optional.empty();
            }

            longUrl = mapping.getLongUrl();
            redis.opsForValue().set(key, longUrl, 1, TimeUnit.HOURS);
        }

        // ⚡ Async analytics and click count
        analytics.recordClick(alias, ip, ua, country);
        incrementClickCountAsync(alias);

        return Optional.of(longUrl);
    }

    private void incrementClickCountAsync(String alias) {
        // ✅ Use CompletableFuture instead of new Thread() for clean async handling
        CompletableFuture.runAsync(() -> repo.findById(alias).ifPresent(mapping -> {
            mapping.incrementClickCount();
            repo.save(mapping);
        }));
    }

    //    private void incrementClickCountAsync(String alias) {
//
//        Consumer<UrlMapping> consumer = mapping -> {
//            mapping.incrementClickCount();
//            repo.save(mapping);
//        };
//
//        Runnable runnable = () -> repo.findById(alias).ifPresent(consumer);
//
//        CompletableFuture.runAsync(runnable);
//    }

    public Optional<UrlMapping> getInfo(String alias) {
        return repo.findById(alias);
    }

    private String cacheKey(String alias) {
        return "alias:" + alias;
    }

}
