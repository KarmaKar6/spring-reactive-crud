package main.java.com.tiket.tix.hotel.integrator.framework.rest.web.config;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;

@Configuration
public class MetricsConfig {

    @Bean
    MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config().commonTags("app", "tiket-crud-app", "layer", "rest");
    }
    // Web/HTTP, Mongo (reactive) and Redis Lettuce metrics are auto-bound by Boot.
}
