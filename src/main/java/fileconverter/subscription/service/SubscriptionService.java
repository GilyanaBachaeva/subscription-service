package fileconverter.subscription.service;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.domain.SubscriptionType;
import fileconverter.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository repository;

    public Subscription getSubscription(String keycloakLogin) {
        return repository.findByKeycloakLogin(keycloakLogin)
                .orElseGet(() -> createDefaultFreeSubscription(keycloakLogin));
    }

    public void downgradeToFree(String keycloakLogin) {
        repository.findByKeycloakLogin(keycloakLogin)
                .ifPresentOrElse(
                        sub -> {
                            sub.setType(SubscriptionType.FREE);
                            sub.setExpiryDate(LocalDateTime.now().plusYears(100));
                            repository.save(sub);
                        },
                        () -> createDefaultFreeSubscription(keycloakLogin)
                );
    }

    private Subscription createDefaultFreeSubscription(String keycloakLogin) {
        Subscription sub = Subscription.builder()
                .keycloakLogin(keycloakLogin)
                .type(SubscriptionType.FREE)
                .expiryDate(LocalDateTime.now().plusYears(100))
                .build();
        return repository.save(sub);
    }
}
