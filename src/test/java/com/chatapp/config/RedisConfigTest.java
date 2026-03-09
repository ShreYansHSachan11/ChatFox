package com.chatapp.config;

import com.chatapp.model.Message;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for RedisConfig class.
 * Tests Redis configuration, connection, and serialization setup.
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.yml")
@org.springframework.test.context.ActiveProfiles("test")
class RedisConfigTest {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private Jackson2JsonRedisSerializer<Message> messageSerializer;
    
    @Autowired
    private RedisConnectionFactory connectionFactory;
    
    @Autowired
    private RedisMessageListenerContainer messageListenerContainer;
    
    @Test
    void testRedisTemplateBeanCreation() {
        assertNotNull(redisTemplate, "RedisTemplate bean should be created");
        assertNotNull(redisTemplate.getConnectionFactory(), "RedisTemplate should have a connection factory");
    }
    
    @Test
    void testMessageSerializerBeanCreation() {
        assertNotNull(messageSerializer, "Message serializer bean should be created");
    }
    
    @Test
    void testRedisConnection() {
        // Test that we can connect to Redis
        assertDoesNotThrow(() -> {
            connectionFactory.getConnection().ping();
        }, "Should be able to connect to Redis and ping");
    }
    
    @Test
    void testSerializationDeserialization() {
        // Test that serialization and deserialization work correctly
        String testKey = "test:message:serialization";
        Message originalMessage = new Message("testUser", "Hello, World!", "2024-01-15T10:30:00Z");
        
        // Store the message
        redisTemplate.opsForValue().set(testKey, originalMessage);
        
        // Retrieve the message
        Object retrieved = redisTemplate.opsForValue().get(testKey);
        
        assertNotNull(retrieved, "Retrieved message should not be null");
        assertTrue(retrieved instanceof Message, "Retrieved object should be a Message instance");
        
        Message retrievedMessage = (Message) retrieved;
        assertEquals(originalMessage.getParticipant(), retrievedMessage.getParticipant());
        assertEquals(originalMessage.getMessage(), retrievedMessage.getMessage());
        assertEquals(originalMessage.getTimestamp(), retrievedMessage.getTimestamp());
        
        // Cleanup
        redisTemplate.delete(testKey);
    }
    
    @Test
    void testMessageListenerContainerBeanCreation() {
        assertNotNull(messageListenerContainer, "MessageListenerContainer bean should be created");
        assertNotNull(messageListenerContainer.getConnectionFactory(), "MessageListenerContainer should have a connection factory");
        assertTrue(messageListenerContainer.isRunning(), "MessageListenerContainer should be running");
    }
}
