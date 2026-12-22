package com.site.bill_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

@Configuration
@EnableScheduling   // turns on @Scheduled methods (the daily job)
public class TimeConfig {

    // One shared clock for "today". Tests can replace it with a fixed date.
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}