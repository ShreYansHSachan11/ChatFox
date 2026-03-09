# Redis Chat Application

A Spring Boot chat application using Redis as the primary datastore for real-time messaging.

## Features

- Create and join chat rooms
- Send and receive messages in real-time
- Retrieve chat history
- Redis Pub/Sub for real-time message distribution
- RESTful API endpoints

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Redis 6.0+ (running on localhost:6379)

## Project Structure

```
src/
├── main/
│   ├── java/com/chatapp/
│   │   ├── RedisChatApplication.java  # Main application class
│   │   ├── controller/                # REST controllers
│   │   ├── service/                   # Business logic layer
│   │   ├── model/                     # Data models and DTOs
│   │   ├── config/                    # Configuration classes
│   │   └── exception/                 # Custom exceptions
│   └── resources/
│       └── application.yml            # Application configuration
└── test/
    ├── java/com/chatapp/              # Test classes
    └── resources/
        └── application-test.yml       # Test configuration
```

## Dependencies

- **spring-boot-starter-web**: REST API support
- **spring-boot-starter-data-redis**: Redis integration
- **lettuce-core**: Redis client
- **jackson-databind**: JSON serialization
- **jqwik**: Property-based testing framework
- **embedded-redis**: Embedded Redis for testing

## Configuration

Redis connection settings in `application.yml`:

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
```

## Building and Running

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run tests
mvn test
```

## Redis Data Structures

- **Chat Room Metadata**: Hash `chatroom:{roomId}`
- **Participants**: Set `chatroom:{roomId}:participants`
- **Messages**: List `chatroom:{roomId}:messages`
- **Pub/Sub Channel**: `chatroom:{roomId}:channel`

## API Endpoints

- `POST /api/chatapp/chatrooms` - Create a chat room
- `POST /api/chatapp/chatrooms/{roomId}/join` - Join a chat room
- `POST /api/chatapp/chatrooms/{roomId}/messages` - Send a message
- `GET /api/chatapp/chatrooms/{roomId}/messages?limit=10` - Get message history

## Testing

The project uses both unit tests and property-based tests:

- **Unit tests**: Verify specific examples and edge cases
- **Property tests**: Verify universal properties across randomized inputs using jqwik

Run all tests:
```bash
mvn test
```
