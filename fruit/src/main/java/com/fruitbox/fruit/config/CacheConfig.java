package com.fruitbox.fruit.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import java.time.Duration;

/**
 * Cache Configuration for Redis Integration
 * 
 * Features:
 * - Redis-backed caching
 * - Configurable TTL (Time To Live)
 * - Cache names: FRUIT_BOXES, SUBSCRIPTIONS, USERS
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Configure Redis cache manager with custom TTL for different caches
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1));

        RedisCacheConfiguration fruitBoxConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(6));  // Fruit boxes cached longer

        RedisCacheConfiguration subscriptionConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30));  // Subscriptions refreshed more often

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withCacheConfiguration("FRUIT_BOXES", fruitBoxConfig)
                .withCacheConfiguration("SUBSCRIPTIONS", subscriptionConfig)
                .build();
    }
}
