package fileconverter.subscription.repository;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.domain.SubscriptionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {

    List<Subscription> findByTypeAndExpiryDateBefore(
            SubscriptionType type,
            LocalDateTime expiryDate
    );
}
