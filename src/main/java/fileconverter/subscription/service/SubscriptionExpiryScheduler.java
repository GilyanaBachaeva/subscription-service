package fileconverter.subscription.service;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.domain.SubscriptionType;
import fileconverter.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SubscriptionExpiryScheduler {

    private final SubscriptionRepository repository;
    private final SubscriptionService subscriptionService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedRate = 300_000) // каждые 5 минут
    public void checkExpiredSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<Subscription> expired = repository.findByTypeAndExpiryDateBefore(
                SubscriptionType.PREMIUM, now
        );

        for (Subscription sub : expired) {
            subscriptionService.downgradeToFree(sub.getUserLogin());
            // Отправляем событие в Kafka для инвалидации кеша в других сервисах
            kafkaTemplate.send("subscription-downgraded", sub.getUserLogin());
        }
    }
}
