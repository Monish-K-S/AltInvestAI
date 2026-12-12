package com.altinvest.altinvestai.config;

import com.altinvest.altinvestai.entity.Opportunity;
import com.altinvest.altinvestai.entity.Risk;
import com.altinvest.altinvestai.repository.OpportunityRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    ApplicationRunner seedOpportunities(OpportunityRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.saveAll(List.of(
                new Opportunity("OPP-101", "Bengaluru Cold Storage Fund",
                    new BigDecimal("25000"), 40, 9, 11, Risk.LOW, 24,
                    "Units can be sold back only after the lock-in, subject to buyer availability."),
                new Opportunity("OPP-102", "Vintage Whisky Cask Pool",
                    new BigDecimal("50000"), 3, 12, 16, Risk.MEDIUM, 60,
                    "No early exit."),
                new Opportunity("OPP-103", "Indie Film Slate 2027",
                    new BigDecimal("10000"), 500, 0, 30, Risk.HIGH, 36,
                    "Returns depend on box office. Capital can be lost.")
            ));
        };
    }
}
