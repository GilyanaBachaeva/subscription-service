package fileconverter.subscription.controller;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService; // внедрение через конструктор

    @GetMapping("/{keycloakLogin}")
    public Subscription getSubscription(@PathVariable String keycloakLogin) {
        return subscriptionService.getSubscription(keycloakLogin);
    }
}
