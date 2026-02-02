package fileconverter.subscription.repository;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.domain.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
    Optional<Subscription> findByKeycloakLogin(String keycloakLogin);
    List<Subscription> findByTypeAndExpiryDateBefore(SubscriptionType type, LocalDateTime date);
}
