package fileconverter.subscription.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "subscriptions")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Subscription {

    @Id
    @Column(nullable = false, unique = true)
    private String userLogin; // ← логин из Keycloak (preferred_username)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionType type;

    @Column(nullable = false)
    private LocalDateTime expiryDate;
}
