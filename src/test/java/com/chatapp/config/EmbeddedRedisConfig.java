package com.chatapp.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import redis.embedded.RedisServer;

import java.io.IOException;

/**
 * Configuration class for embedded Redis server used in tests.
 * Starts an embedded Redis instance on a test-specific port.
 * 
 * NOTE: Currently disabled - tests use real Redis server on port 6379.
 * Embedded Redis library has compatibility issues with Windows/Java 22.
 */
@Configuration
@Profile("embedded-redis")  // Changed from "test" to "embedded-redis" to disable
public class EmbeddedRedisConfig {
    
    @Value("${spring.redis.port}")
    private int redisPort;
    
    private RedisServer redisServer;
    
    @PostConstruct
    public void startRedis() throws IOException {
        redisServer = new RedisServer(redisPort);
        redisServer.start();
    }
    
    @PreDestroy
    public void stopRedis() {
        if (redisServer != null) {
            redisServer.stop();
        }
    }
}
