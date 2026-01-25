package fileconverter.subscription.controller;

import fileconverter.subscription.domain.Subscription;
import fileconverter.subscription.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/{userLogin}")
    public Subscription getSubscription(@PathVariable String userLogin) {
        return subscriptionService.getSubscription(userLogin);
    }
}
