package com.altinvest.altinvestai.dto;

import com.altinvest.altinvestai.entity.Opportunity;

import java.math.BigDecimal;

public record OpportunityResponse(
        String id,
        String name,
        BigDecimal unitPrice,
        int unitsLeft,
        int expectedReturnMin,
        int expectedReturnMax,
        String returnRange,
        String risk,
        int lockInMonths,
        String exit
) {

    public static OpportunityResponse from(Opportunity opportunity) {
        return new OpportunityResponse(
                opportunity.getId(),
                opportunity.getName(),
                opportunity.getUnitPrice(),
                opportunity.getUnitsLeft(),
                opportunity.getExpectedReturnMin(),
                opportunity.getExpectedReturnMax(),
                opportunity.getExpectedReturnMin() + "-" + opportunity.getExpectedReturnMax() + "%",
                opportunity.getRisk().name(),
                opportunity.getLockInMonths(),
                opportunity.getExitDescription()
        );
    }
}
