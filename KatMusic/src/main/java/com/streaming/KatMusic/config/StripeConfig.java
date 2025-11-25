package com.streaming.KatMusic.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;

@Configuration
public class StripeConfig {

    @Value("${stripe.api.key:sk_test_51EXAMPLE}")
    private String stripeApiKey;

    @Value("${stripe.publishable.key:pk_test_51EXAMPLE}")
    private String stripePublishableKey;

    @PostConstruct
    public void initStripe() {
        Stripe.apiKey = stripeApiKey;
    }

    @Bean
    public String stripePublishableKey() {
        return stripePublishableKey;
    }
}
