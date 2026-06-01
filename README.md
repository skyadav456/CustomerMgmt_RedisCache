# 🗃️ Customer Management System — Redis Caching with Spring Boot

> Reduce database load and serve customer data at millisecond speed using Redis as a distributed cache layer in a Spring Boot 4.x application.

---

## 📌 Overview

This project demonstrates enterprise-level caching in a **Spring Boot 4.x** application using **Redis**. It models a banking/fintech use case where customer data is frequently read and must be served with minimal latency.

Every GET, PUT, and DELETE operation is cache-aware — reducing MySQL round-trips and improving throughput dramatically.

---

## 🚀 Why Redis Cache?

**Without caching**, every request hits the database directly:

```
Client → Spring Boot → MySQL
Response time: ~3000–5000 ms
```

**With Redis**, only the first request reaches MySQL:

```
Client → Spring Boot → Redis (Cache Hit) → Response  ✅ ~2–5 ms
                              ↓ (Cache Miss)
                           MySQL → Store in Redis → Response
```

---

## 🛠️ Technology Stack

| Technology       | Version  |
|------------------|----------|
| Java             | 21       |
| Spring Boot      | 3.x      |
| Spring Data JPA  | Latest   |
| Spring Cache     | Abstraction |
| MySQL            | 8+       |
| Redis            | Latest   |
| Maven            | Latest   |
| Docker           | Latest   |

---

## 📁 Project Structure

```
src/main/java/com/bank/customer/
│
├── config/
│   ├── CacheConfig.java         # Cache manager configuration
│   └── RedisConfig.java         # Redis connection & serialization
│
├── controller/
│   └── CustomerController.java  # REST endpoints
│
├── entity/
│   └── Customer.java            # JPA entity
│
├── repository/
│   └── CustomerRepository.java  # Spring Data JPA repository
│
├── service/
│   ├── CustomerService.java         # Service interface
│   └── CustomerServiceImpl.java     # Cache-annotated implementation
│
└── CustomerApplication.java     # Entry point (@EnableCaching)
```

---

## 🔄 Application Flow

```
Client Request
     │
     ▼
CustomerController
     │
     ▼
CustomerService
     │
     ▼
Redis Cache
  ┌──┴──┐
  │     │
Hit   Miss
  │     │
  ▼     ▼
Return  MySQL DB
Data      │
          ▼
      Store in Redis
          │
          ▼
       Response
```

---

## ⚙️ Cache Annotations

### `@Cacheable` — Read from cache, populate on miss

```java
@Cacheable(value = "customers", key = "'customer:' + #id")
public Customer getCustomer(Long id) {
    return repository.findById(id).orElseThrow();
}
```

| Request | Behavior |
|---------|----------|
| First   | Database call → store in Redis |
| Subsequent | Served directly from Redis |

---

### `@CachePut` — Always update cache after write

```java
@CachePut(value = "customers", key = "'customer:' + #customer.customerId")
public Customer updateCustomer(Customer customer) {
    return repository.save(customer);
}
```

---

### `@CacheEvict` — Remove entry on delete

```java
@CacheEvict(value = "customers", key = "'customer:' + #id")
public void deleteCustomer(Long id) {
    repository.deleteById(id);
}
```

---

## 🧩 Redis Configuration

### Cache TTL

```java
RedisCacheConfiguration.defaultCacheConfig()
    .entryTtl(Duration.ofMinutes(10))   // Auto-expire after 10 minutes
    .serializeValuesWith(
        RedisSerializationContext.SerializationPair
            .fromSerializer(new GenericJackson2JsonRedisSerializer()))
    .disableCachingNullValues();
```

### JSON Serialization

Instead of binary (`\xAC\xED\x00...`), Redis stores clean JSON:

```json
{
  "customerId": 101,
  "customerName": "Sharad",
  "email": "sharad@gmail.com"
}
```

---

## 🔑 Redis Key Design

```
✅ Good:  customers::customer:101
❌ Bad:   101
```

Well-named keys prevent collisions, support wildcard queries, and make debugging intuitive.

---

## 📡 REST API Reference

| Method | Endpoint             | Description         | Cache Behavior        |
|--------|----------------------|---------------------|-----------------------|
| POST   | `/api/customers/`    | Create customer     | —                     |
| GET    | `/api/customers/{id}`| Get customer by ID  | `@Cacheable`          |
| PUT    | `/api/customers/`    | Update customer     | `@CachePut`           |
| DELETE | `/api/customers/{id}`| Delete customer     | `@CacheEvict`         |

### Sample Request — Create Customer

```http
POST /customers
Content-Type: application/json

{
  "customerId": 1,
  "customerName": "Sharad",
  "email": "sharad@gmail.com",
  "mobile": "9999999999",
  "city": "Lucknow"
}
```

---

## 🐳 Running Redis with Docker

```bash
# Pull Redis image
docker pull redis

# Start Redis container on port 6379
docker run -d --name redis -p 6379:6379 redis

# Verify it's running
docker ps
```

---

## 🖥️ Redis CLI Commands

```bash
# Connect to Redis inside Docker
docker exec -it redis redis-cli

# List all keys
KEYS *

# View cached data
GET customers::customer:101

# Check TTL (seconds remaining)
TTL customers::customer:101

# Delete a specific key
DEL customers::customer:101

# Clear all cache
FLUSHALL
```

---

## 📊 Performance Comparison

| Metric              | Without Cache      | With Redis Cache       |
|---------------------|--------------------|------------------------|
| Customer Lookup     | 3000–5000 ms       | 2–5 ms                 |
| DB Queries          | Every request      | First request only     |
| Scalability         | Moderate           | High                   |
| Throughput          | Low                | High                   |
| User Experience     | Slow               | Near-instant           |

---

## ✅ Best Practices

**Do:**
- Cache frequently read, rarely changed data
- Always configure TTL — never use infinite cache
- Use JSON serialization for readability and portability
- Use meaningful, namespaced cache keys
- Cache DTOs, not JPA entities (to avoid lazy-loading issues)
- Monitor cache hit/miss ratios via Actuator

**Avoid:**
- Caching huge or frequently changing objects
- Binary (Java default) serialization
- Skipping TTL — stale data is a silent bug
- Caching JPA entities with bidirectional relationships

---

## 🎯 Learning Outcomes

By working through this project, you will understand:

- Spring Cache abstraction and how it wraps service methods
- `RedisCacheManager` and `RedisTemplate` configuration
- Difference between `@Cacheable`, `@CachePut`, and `@CacheEvict`
- TTL-based expiration and cache eviction strategies
- JSON serialization vs Java binary serialization
- Cache key design and namespace management
- Performance optimization patterns used in production

---

## 🔭 Future Enhancements

- [ ] Redis Cluster for horizontal scaling
- [ ] Caffeine + Redis multi-level cache (L1 + L2)
- [ ] Spring Boot Actuator + cache metrics endpoint
- [ ] Prometheus + Grafana dashboards for cache monitoring
- [ ] Cache warming on application startup
- [ ] Cache stampede prevention (probabilistic early expiry / locking)
- [ ] Distributed locking with Redisson

---

## 🏁 Conclusion

This project serves as a solid, production-inspired foundation for understanding Redis caching in Java applications. The patterns demonstrated here — cache-aside, TTL management, eviction on mutation — are the same patterns used in banking, fintech, e-commerce, and microservices systems at scale.

---

## 📄 License

This project is intended for educational purposes.
