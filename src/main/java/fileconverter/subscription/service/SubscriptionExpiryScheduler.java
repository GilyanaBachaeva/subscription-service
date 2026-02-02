package fileconverter.subscription.service;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.domain.SubscriptionType;
import fileconverter.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // ← добавьте этот импорт
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j // ← эта аннотация даёт переменную log
public class SubscriptionExpiryScheduler {

    private final SubscriptionRepository repository;
    private final SubscriptionService subscriptionService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.scheduler.subscription-check-interval-ms:300000}")
    private long checkIntervalMs;

    @Scheduled(fixedRateString = "${app.scheduler.subscription-check-interval-ms:300000}")
    public void checkExpiredSubscriptions() {
        log.info("Starting check for expired premium subscriptions...");

        LocalDateTime now = LocalDateTime.now();
        List<Subscription> expiredSubscriptions = repository.findByTypeAndExpiryDateBefore(
                SubscriptionType.PREMIUM, now
        );

        if (expiredSubscriptions.isEmpty()) {
            log.info("No expired subscriptions found.");
            return;
        }

        log.info("Found {} expired premium subscription(s). Downgrading to FREE...", expiredSubscriptions.size());

        for (Subscription sub : expiredSubscriptions) {
            String keycloakLogin = sub.getKeycloakLogin();
            subscriptionService.downgradeToFree(keycloakLogin);
            kafkaTemplate.send("subscription-downgraded", keycloakLogin);
            log.info("Downgraded subscription for user: {}", keycloakLogin);
        }
    }
}


