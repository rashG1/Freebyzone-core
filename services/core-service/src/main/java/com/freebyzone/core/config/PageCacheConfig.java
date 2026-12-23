package com.freebyzone.core.config;

import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.common.PageCache;
import com.freebyzone.core.offer.OfferView;
import com.freebyzone.core.room.RoomCard;
import com.freebyzone.core.room.RoomPage;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

@Configuration
@EnableCaching
public class PageCacheConfig implements CachingConfigurer {

    @Bean
    RedisCacheManagerBuilderCustomizer pages(JsonMapper mapper, PageSettings settings) {
        return caches -> caches
                .withCacheConfiguration(PageCache.OFFERS, page(mapper, listOf(mapper, OfferView.class), settings))
                .withCacheConfiguration(PageCache.OFFER, page(mapper, mapper.constructType(OfferView.class), settings))
                .withCacheConfiguration(PageCache.ROOMS, page(mapper, listOf(mapper, RoomCard.class), settings))
                .withCacheConfiguration(PageCache.ROOM, page(mapper, mapper.constructType(RoomPage.class), settings));
    }

    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }

    private static JavaType listOf(JsonMapper mapper, Class<?> item) {
        return mapper.getTypeFactory().constructParametricType(ListPage.class, item);
    }

    private static RedisCacheConfiguration page(JsonMapper mapper, JavaType type, PageSettings settings) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith("pages:")
                .disableCachingNullValues()
                .entryTtl(settings.keepFor())
                .serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(mapper, type)));
    }
}
