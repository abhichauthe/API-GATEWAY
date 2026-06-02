package com.dailycodebuffer.CloudGateway;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Mono;

import java.time.Duration;

@SpringBootApplication
public class CloudGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(CloudGatewayApplication.class, args);
	}

	// ✅ Fixed: userKeySolver → userKeyResolver
	@Bean
	KeyResolver userKeyResolver() {
		return exchange -> Mono.just("userKey");
	}

	@Bean
	public Customizer<Resilience4JCircuitBreakerFactory> defaultCustomizer() {

		CircuitBreakerConfig circuitBreakerConfig =
				CircuitBreakerConfig.custom()
						.failureRateThreshold(50)
						.waitDurationInOpenState(Duration.ofSeconds(10))
						.slidingWindowSize(10)
						.build();

		return factory ->
				factory.configureDefault(id ->
						new org.springframework.cloud.circuitbreaker.resilience4j
								.Resilience4JConfigBuilder(id)
								.circuitBreakerConfig(circuitBreakerConfig)
								.build());
	}
}