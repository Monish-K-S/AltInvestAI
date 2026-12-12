package com.altinvest.altinvestai.service;

import java.math.BigDecimal;
import java.util.List;

public record InvestmentCalculation(
        String opportunityId,
        String name,
        BigDecimal requestedAmount,
        BigDecimal unitPrice,
        int unitsAffordable,
        BigDecimal totalCost,
        BigDecimal remaining,
        int availableUnits,
        boolean withinInventory,
        List<String> warnings
) {

    public InvestmentCalculation {
        warnings = List.copyOf(warnings);
    }
}
