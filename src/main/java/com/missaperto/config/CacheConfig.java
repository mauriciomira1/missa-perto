package com.missaperto.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableCaching
@EnableScheduling
public class CacheConfig {

  public static final String NOMINATIM_CACHE = "nominatimSearch";
  public static final String OVERPASS_CACHE = "overpassNearby";

  @Bean
  @Primary
  public CacheManager cacheManager(
      @Value("${app.cache.nominatim-ttl-hours}") long nominatimHours,
      @Value("${app.cache.overpass-ttl-hours}") long overpassHours) {
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.registerCustomCache(
        NOMINATIM_CACHE,
        Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofHours(nominatimHours))
            .maximumSize(500)
            .build());
    cacheManager.registerCustomCache(
        OVERPASS_CACHE,
        Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofHours(overpassHours))
            .maximumSize(1000)
            .build());
    return cacheManager;
  }
}
