package com.altinvest.altinvestai.service;

import java.util.List;

public record RiskFacts(
        String opportunityId,
        String name,
        String risk,
        String returnRange,
        int lockInMonths,
        List<String> caveats
) {

    public RiskFacts {
        caveats = List.copyOf(caveats);
    }
}
