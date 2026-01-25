package fileconverter.subscription.service;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.domain.SubscriptionType;
import fileconverter.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository repository;
    private final RedisTemplate<String, Subscription> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "subscription:";

    public Subscription getSubscription(String userLogin) {
        String cacheKey = CACHE_KEY_PREFIX + userLogin;

        // 1. Попробовать из кеша
        ValueOperations<String, Subscription> ops = redisTemplate.opsForValue();
        Subscription cached = ops.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 2. Из БД
        Subscription sub = repository.findById(userLogin)
                .orElseGet(() -> createDefaultFreeSubscription(userLogin));

        // 3. Сохранить в кеш с TTL
        long ttlSeconds = calculateTtl(sub);
        ops.set(cacheKey, sub, ttlSeconds, TimeUnit.SECONDS);

        return sub;
    }

    public void downgradeToFree(String userLogin) {
        Subscription sub = repository.findById(userLogin)
                .map(s -> {
                    s.setType(SubscriptionType.FREE);
                    s.setExpiryDate(LocalDateTime.now().plusYears(100)); // "вечная" бесплатная
                    return repository.save(s);
                })
                .orElseGet(() -> createDefaultFreeSubscription(userLogin));

        // Инвалидировать кеш
        redisTemplate.delete(CACHE_KEY_PREFIX + userLogin);
    }

    private Subscription createDefaultFreeSubscription(String login) {
        Subscription sub = Subscription.builder()
                .userLogin(login)
                .type(SubscriptionType.FREE)
                .expiryDate(LocalDateTime.now().plusYears(100))
                .build();
        return repository.save(sub);
    }

    private long calculateTtl(Subscription sub) {
        if (sub.getType() == SubscriptionType.FREE) {
            return 3600; // 1 час
        }
        long seconds = Duration.between(LocalDateTime.now(), sub.getExpiryDate()).getSeconds();
        return Math.max(60, seconds); // минимум 1 минута
    }
}
