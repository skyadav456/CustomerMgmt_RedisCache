package com.sharad.customermgmt_rediscache.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class CacheConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {


        RedisSerializationContext.SerializationPair<String> keySerializer =
                RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer());

        RedisSerializationContext.SerializationPair<Object> valueSerializer =
                RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer());
       /*
        // default for all
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(10));
       */

        // setting custom entryTTL for customer and account
        RedisCacheConfiguration customerConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .serializeKeysWith(keySerializer)   // Standardizes the key text
                .serializeValuesWith(valueSerializer);   // customer entity to JSON

        RedisCacheConfiguration accountConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(30))
                .serializeKeysWith(keySerializer)   // Standardizes the key text
                .serializeValuesWith(valueSerializer);

        Map<String,RedisCacheConfiguration> cacheConfig= new HashMap<>();
        cacheConfig.put("customer",customerConfig);
        cacheConfig.put("account",accountConfig);

        return RedisCacheManager.builder(connectionFactory)
               // .cacheDefaults(config)
                .withInitialCacheConfigurations(cacheConfig)
                .build();
    }


    /*
    * We crete customize cacheConfig according to requirement
    * bacause default is not enough for the production
    * TTL
    * Serialization
    * Null Value Handling
    * KeyPrefixs
    * Transaction Awareness
    * pre Cache configuration
    *
    * */

}
