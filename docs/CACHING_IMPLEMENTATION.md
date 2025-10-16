# 🍕 Smart Delivery System - Caching Implementation

## 📋 Caching Strategy for Food Delivery

### **What to Cache in Food Delivery System**

1. **Restaurant Data** (Changes rarely)

   - Restaurant details, menus, cuisines
   - TTL: 2-4 hours

2. **User Data** (Moderately dynamic)

   - User profiles, preferences, addresses
   - TTL: 1-2 hours

3. **Order Data** (Dynamic but frequently accessed)

   - Active orders, order history
   - TTL: 15-30 minutes

4. **Search Results** (Expensive to compute)

   - Restaurant search, filter results
   - TTL: 10-15 minutes

5. **Location Data** (Rarely changes)
   - Delivery zones, distance calculations
   - TTL: 6-12 hours

## 🏗️ Implementation for Your Services

### **1. User Service Caching**

```java
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Cache user profile (accessed frequently)
    @Cacheable(value = "user-profiles", key = "#userId")
    public User getUserProfile(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    // Cache user addresses (don't change often)
    @Cacheable(value = "user-addresses", key = "#userId")
    public List<Address> getUserAddresses(Long userId) {
        return addressRepository.findByUserId(userId);
    }

    // Cache user preferences (used for recommendations)
    @Cacheable(value = "user-preferences", key = "#userId", unless = "#result.isEmpty()")
    public UserPreferences getUserPreferences(Long userId) {
        return preferencesRepository.findByUserId(userId);
    }

    // Update operations should clear/update cache
    @CachePut(value = "user-profiles", key = "#user.id")
    public User updateUserProfile(User user) {
        return userRepository.save(user);
    }

    @CacheEvict(value = {"user-profiles", "user-addresses"}, key = "#userId")
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}
```

### **2. Restaurant Service Caching**

```java
@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    // Cache restaurant details (don't change frequently)
    @Cacheable(value = "restaurants", key = "#restaurantId")
    public Restaurant getRestaurant(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found"));
    }

    // Cache menu items (expensive to load with prices/variations)
    @Cacheable(value = "restaurant-menus", key = "#restaurantId")
    public List<MenuItem> getRestaurantMenu(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndActiveTrue(restaurantId);
    }

    // Cache search results (expensive operation)
    @Cacheable(value = "restaurant-search",
               key = "#location + '_' + #cuisine + '_' + #sortBy",
               unless = "#result.isEmpty()")
    public List<Restaurant> searchRestaurants(String location, String cuisine, String sortBy) {
        return restaurantRepository.findRestaurants(location, cuisine, sortBy);
    }

    // Cache nearby restaurants (based on coordinates)
    @Cacheable(value = "nearby-restaurants",
               key = "#latitude + '_' + #longitude + '_' + #radiusKm")
    public List<Restaurant> getNearbyRestaurants(double latitude, double longitude, int radiusKm) {
        return restaurantRepository.findNearbyRestaurants(latitude, longitude, radiusKm);
    }

    // Update menu should clear restaurant cache
    @CacheEvict(value = {"restaurant-menus", "restaurants"}, key = "#restaurantId")
    public MenuItem updateMenuItem(Long restaurantId, MenuItem menuItem) {
        MenuItem saved = menuItemRepository.save(menuItem);
        // Also clear search cache as ratings/availability might change
        cacheManager.getCache("restaurant-search").clear();
        return saved;
    }
}
```

### **3. Order Service Caching**

```java
@Service
public class OrderService {

    // Cache active orders (frequently checked by users and delivery partners)
    @Cacheable(value = "active-orders", key = "#userId")
    public List<Order> getActiveOrders(Long userId) {
        return orderRepository.findByUserIdAndStatusIn(userId,
            Arrays.asList(OrderStatus.CONFIRMED, OrderStatus.PREPARING, OrderStatus.OUT_FOR_DELIVERY));
    }

    // Cache order history (pagination is important)
    @Cacheable(value = "order-history", key = "#userId + '_' + #page + '_' + #size")
    public Page<Order> getOrderHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return orderRepository.findByUserId(userId, pageable);
    }

    // Cache order details (accessed multiple times during order lifecycle)
    @Cacheable(value = "order-details", key = "#orderId")
    public Order getOrderDetails(Long orderId) {
        return orderRepository.findByIdWithItems(orderId)
            .orElseThrow(() -> new OrderNotFoundException("Order not found"));
    }

    // Cache delivery fee calculations (expensive operation)
    @Cacheable(value = "delivery-fees",
               key = "#restaurantId + '_' + #deliveryAddress.hashCode()")
    public BigDecimal calculateDeliveryFee(Long restaurantId, Address deliveryAddress) {
        return deliveryCalculationService.calculateFee(restaurantId, deliveryAddress);
    }

    // Creating order should clear relevant caches
    @CacheEvict(value = {"active-orders", "order-history"}, key = "#order.userId")
    public Order createOrder(Order order) {
        Order savedOrder = orderRepository.save(order);

        // Cache the new order details immediately
        cacheManager.getCache("order-details").put(savedOrder.getId(), savedOrder);

        return savedOrder;
    }

    // Order status updates should update cache
    @CachePut(value = "order-details", key = "#orderId")
    @CacheEvict(value = "active-orders", key = "#order.userId")
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = getOrderDetails(orderId);
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }
}
```

## ⚙️ Redis Configuration for Your System

### **application.yml**

```yaml
spring:
  cache:
    type: redis
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD:}
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 20
        max-idle: 10
        min-idle: 5
        max-wait: 2000ms

# Custom cache configurations
cache:
  config:
    user-profiles:
      ttl: 3600 # 1 hour
    user-addresses:
      ttl: 7200 # 2 hours
    restaurants:
      ttl: 14400 # 4 hours
    restaurant-menus:
      ttl: 7200 # 2 hours
    restaurant-search:
      ttl: 900 # 15 minutes
    nearby-restaurants:
      ttl: 1800 # 30 minutes
    active-orders:
      ttl: 300 # 5 minutes
    order-history:
      ttl: 1800 # 30 minutes
    order-details:
      ttl: 3600 # 1 hour
    delivery-fees:
      ttl: 21600 # 6 hours
```

### **Cache Configuration Class**

```java
@Configuration
@EnableCaching
public class CacheConfig {

    @Value("#{${cache.config}}")
    private Map<String, Map<String, Integer>> cacheConfigs;

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory(
            new RedisStandaloneConfiguration("localhost", 6379));
    }

    @Bean
    public CacheManager cacheManager() {
        RedisCacheManager.Builder builder = RedisCacheManager.builder(redisConnectionFactory());

        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        // Configure each cache with its specific TTL
        cacheConfigs.forEach((cacheName, config) -> {
            int ttl = config.get("ttl");
            cacheConfigurations.put(cacheName,
                RedisCacheConfiguration.defaultCacheConfig()
                    .entryTtl(Duration.ofSeconds(ttl))
                    .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                    .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer())));
        });

        return builder
            .cacheDefaults(RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))) // Default TTL
            .withInitialCacheConfigurations(cacheConfigurations)
            .build();
    }

    @Bean
    public CacheMetrics cacheMetrics(MeterRegistry meterRegistry) {
        return new CacheMetrics(meterRegistry);
    }
}
```

## 📊 Cache Monitoring Dashboard

### **Cache Statistics Endpoint**

```java
@RestController
@RequestMapping("/api/admin/cache")
public class CacheAdminController {

    @Autowired
    private CacheManager cacheManager;

    @GetMapping("/stats")
    public Map<String, CacheStats> getCacheStatistics() {
        Map<String, CacheStats> stats = new HashMap<>();

        cacheManager.getCacheNames().forEach(cacheName -> {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache instanceof RedisCache) {
                RedisCache redisCache = (RedisCache) cache;
                stats.put(cacheName, getCacheStats(redisCache));
            }
        });

        return stats;
    }

    @PostMapping("/clear/{cacheName}")
    public ResponseEntity<String> clearCache(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
            return ResponseEntity.ok("Cache " + cacheName + " cleared successfully");
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/clear-all")
    public ResponseEntity<String> clearAllCaches() {
        cacheManager.getCacheNames().forEach(cacheName -> {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        });
        return ResponseEntity.ok("All caches cleared successfully");
    }

    private CacheStats getCacheStats(RedisCache cache) {
        // Implementation to get Redis-specific statistics
        return CacheStats.builder()
            .name(cache.getName())
            .size(getSize(cache))
            .hitRate(getHitRate(cache))
            .build();
    }
}

@Data
@Builder
class CacheStats {
    private String name;
    private long size;
    private double hitRate;
    private long hits;
    private long misses;
}
```

## 🚀 Performance Optimization Strategies

### **1. Cache Preloading**

```java
@Component
public class DeliverySystemCacheWarmer {

    @EventListener(ApplicationReadyEvent.class)
    @Async
    public void warmUpCaches() {
        log.info("Starting cache warming for delivery system...");

        // Pre-load popular restaurants
        List<Restaurant> popularRestaurants = restaurantService.getPopularRestaurants(100);
        popularRestaurants.forEach(restaurant -> {
            cacheManager.getCache("restaurants").put(restaurant.getId(), restaurant);

            // Also pre-load their menus
            List<MenuItem> menu = menuService.getRestaurantMenu(restaurant.getId());
            cacheManager.getCache("restaurant-menus").put(restaurant.getId(), menu);
        });

        // Pre-load delivery zones
        List<DeliveryZone> zones = deliveryService.getAllDeliveryZones();
        zones.forEach(zone -> {
            cacheManager.getCache("delivery-zones").put(zone.getId(), zone);
        });

        log.info("Cache warming completed");
    }
}
```

### **2. Smart Cache Invalidation**

```java
@Service
public class SmartCacheInvalidation {

    @EventListener
    public void handleRestaurantUpdate(RestaurantUpdatedEvent event) {
        Long restaurantId = event.getRestaurantId();

        // Clear specific restaurant caches
        cacheManager.getCache("restaurants").evict(restaurantId);
        cacheManager.getCache("restaurant-menus").evict(restaurantId);

        // Clear location-based caches if location changed
        if (event.isLocationChanged()) {
            cacheManager.getCache("nearby-restaurants").clear();
            cacheManager.getCache("restaurant-search").clear();
        }
    }

    @EventListener
    public void handleOrderStatusChange(OrderStatusChangedEvent event) {
        Long userId = event.getUserId();

        // Clear user's active orders cache
        cacheManager.getCache("active-orders").evict(userId);

        // If order completed, also clear order history cache
        if (event.getNewStatus() == OrderStatus.DELIVERED) {
            String pattern = userId + "_*"; // Clear all pages
            clearCachePattern("order-history", pattern);
        }
    }
}
```

This implementation provides a solid caching foundation for your Smart Delivery System, improving performance while maintaining data consistency!
