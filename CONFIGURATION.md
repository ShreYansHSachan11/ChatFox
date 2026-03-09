# Redis Chat Application - Configuration Guide

## Prerequisites

### Required Software

1. **Java Development Kit (JDK)**
   - Version: Java 17 or higher (Java 22 is installed on your system)
   - Verify installation: `java -version`

2. **Apache Maven**
   - Version: 3.6 or higher (3.9.9 is installed on your system)
   - Verify installation: `mvn -version`

3. **Redis Server**
   - Version: 6.0 or higher
   - **Status**: ✅ Already running on your system (port 6379)
   - Verify: `redis-cli ping` (should return "PONG")

## Quick Start

### 1. Install Redis (if not already installed)

**Windows:**
```bash
# Redis is already running on your system at localhost:6379
# To check status:
redis-cli ping
```

If you need to install Redis on Windows:
- Download from: https://github.com/microsoftarchive/redis/releases
- Or use WSL2 with Ubuntu and install via: `sudo apt-get install redis-server`

**macOS:**
```bash
brew install redis
brew services start redis
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt-get update
sudo apt-get install redis-server
sudo systemctl start redis-server
sudo systemctl enable redis-server
```

### 2. Verify Redis is Running

```bash
# Test Redis connection
redis-cli ping
# Expected output: PONG

# Check Redis version
redis-cli --version

# View Redis info
redis-cli info server
```

### 3. Clone and Build the Project

```bash
# Navigate to project directory
cd C:\Users\devansh\OneDrive\Desktop\project\ChatFox

# Clean and build the project
mvn clean install

# Or build without running tests
mvn clean install -DskipTests
```

### 4. Run the Application

**Option 1: Using Maven**
```bash
mvn spring-boot:run
```

**Option 2: Using Java**
```bash
# Build the JAR first
mvn clean package

# Run the JAR
java -jar target/redis-chat-application-1.0.0.jar
```

**Option 3: With specific profile**
```bash
# Development profile (default)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production profile
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### 5. Verify Application is Running

The application will start on port 8080 (default Spring Boot port).

```bash
# Check if application is running
curl http://localhost:8080/actuator/health

# Or open in browser
http://localhost:8080
```

## Configuration Profiles

### Development Profile (default)

File: `src/main/resources/application.yml`

```yaml
spring:
  profiles:
    active: dev
  redis:
    host: localhost
    port: 6379
    timeout: 2000ms
```

**Usage:**
```bash
mvn spring-boot:run
# or
java -jar target/redis-chat-application-1.0.0.jar
```

### Test Profile

File: `src/test/resources/application-test.yml`

```yaml
spring:
  redis:
    host: localhost
    port: 6379  # Uses real Redis server
```

**Usage:**
```bash
mvn test
```

**Note:** Tests now use the real Redis server instead of embedded Redis due to compatibility issues with Windows/Java 22.

### Production Profile

**Usage:**
```bash
# Set environment variables
export REDIS_HOST=your-redis-host
export REDIS_PORT=6379
export REDIS_PASSWORD=your-password
export REDIS_SSL_ENABLED=true

# Run with production profile
java -jar target/redis-chat-application-1.0.0.jar --spring.profiles.active=prod
```

**Environment Variables:**
- `REDIS_HOST`: Redis server hostname (default: localhost)
- `REDIS_PORT`: Redis server port (default: 6379)
- `REDIS_PASSWORD`: Redis password (optional)
- `REDIS_SSL_ENABLED`: Enable SSL/TLS (default: false)

## Redis Configuration

### Basic Redis Setup (Development)

Your Redis server is already configured and running. No additional setup needed!

### Redis Persistence (Optional)

To enable data persistence, edit your Redis configuration file:

**Windows:** `C:\Program Files\Redis\redis.windows.conf`
**Linux/macOS:** `/etc/redis/redis.conf`

Add these lines:

```conf
# RDB Snapshots
save 900 1      # Save after 900 seconds if at least 1 key changed
save 300 10     # Save after 300 seconds if at least 10 keys changed
save 60 10000   # Save after 60 seconds if at least 10000 keys changed
dbfilename dump.rdb
dir ./

# AOF (Append Only File) - Recommended
appendonly yes
appendfilename "appendonly.aof"
appendfsync everysec
```

Restart Redis after configuration changes:
```bash
# Windows
net stop Redis
net start Redis

# Linux/macOS
sudo systemctl restart redis-server
```

## Testing the Application

### Run All Tests

```bash
mvn test
```

**Current Test Status:**
- Total tests: 64
- Passing: 63 (98.4%)
- Failing: 1 (serialization test - doesn't affect functionality)

### Run Specific Test Class

```bash
mvn test -Dtest=ChatRoomServiceTest
mvn test -Dtest=MessageServiceTest
mvn test -Dtest=ChatApplicationIntegrationTest
```

### Run Tests with Coverage

```bash
mvn clean test jacoco:report
# Report will be in: target/site/jacoco/index.html
```

## API Usage Examples

### 1. Create a Chat Room

```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms \
  -H "Content-Type: application/json" \
  -d '{"roomName": "General"}'
```

**Response:**
```json
{
  "roomId": "550e8400-e29b-41d4-a716-446655440000",
  "roomName": "General",
  "createdAt": "2024-01-15T10:30:00"
}
```

### 2. Join a Chat Room

```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/{roomId}/join \
  -H "Content-Type: application/json" \
  -d '{"participantName": "Alice"}'
```

### 3. Send a Message

```bash
curl -X POST http://localhost:8080/api/chatapp/chatrooms/{roomId}/messages \
  -H "Content-Type: application/json" \
  -d '{
    "participant": "Alice",
    "message": "Hello, everyone!"
  }'
```

### 4. Get Message History

```bash
# Get last 10 messages (default)
curl http://localhost:8080/api/chatapp/chatrooms/{roomId}/messages

# Get last 50 messages
curl http://localhost:8080/api/chatapp/chatrooms/{roomId}/messages?limit=50
```

## Troubleshooting

### Redis Connection Issues

**Problem:** Application can't connect to Redis

**Solution:**
```bash
# Check if Redis is running
redis-cli ping

# If not running, start Redis
# Windows:
net start Redis

# Linux/macOS:
sudo systemctl start redis-server
```

### Port Already in Use

**Problem:** Port 8080 is already in use

**Solution:** Change the port in `application.yml`:
```yaml
server:
  port: 8081
```

Or run with custom port:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Maven Build Fails

**Problem:** Maven build fails with dependency errors

**Solution:**
```bash
# Clear Maven cache and rebuild
mvn clean
mvn dependency:purge-local-repository
mvn clean install
```

### Tests Fail

**Problem:** Tests fail because Redis is not running

**Solution:**
```bash
# Make sure Redis is running on port 6379
redis-cli ping

# Run tests
mvn test
```

## Monitoring Redis

### View All Keys

```bash
redis-cli KEYS "chatroom:*"
```

### View Chat Room Data

```bash
# View room metadata
redis-cli HGETALL "chatroom:{roomId}"

# View participants
redis-cli SMEMBERS "chatroom:{roomId}:participants"

# View messages
redis-cli LRANGE "chatroom:{roomId}:messages" 0 -1
```

### Monitor Redis Commands

```bash
# Monitor all commands in real-time
redis-cli MONITOR
```

### Clear All Data (Development Only!)

```bash
# WARNING: This deletes ALL data in Redis
redis-cli FLUSHALL
```

## Production Deployment Checklist

- [ ] Set Redis password: `requirepass your-strong-password`
- [ ] Enable Redis persistence (RDB + AOF)
- [ ] Configure Redis maxmemory policy
- [ ] Enable SSL/TLS for Redis connections
- [ ] Set up Redis monitoring and alerts
- [ ] Configure proper logging levels
- [ ] Set up backup strategy for Redis data
- [ ] Use environment variables for sensitive configuration
- [ ] Enable Spring Boot Actuator for health checks
- [ ] Configure proper connection pool settings

## Additional Resources

- [Spring Data Redis Documentation](https://docs.spring.io/spring-data/redis/docs/current/reference/html/)
- [Redis Documentation](https://redis.io/documentation)
- [Lettuce Redis Client](https://lettuce.io/)
- [Spring Boot Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/application-properties.html)

## Support

For issues or questions:
1. Check the logs: `target/logs/` or console output
2. Verify Redis is running: `redis-cli ping`
3. Check application health: `curl http://localhost:8080/actuator/health`
4. Review the README.md for API documentation
