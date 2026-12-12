package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.entity.Opportunity;
import com.altinvest.altinvestai.exception.OpportunityNotFoundException;
import com.altinvest.altinvestai.repository.OpportunityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class InvestmentService {

    private static final Locale INDIA = Locale.forLanguageTag("en-IN");

    private final OpportunityRepository repository;

    public InvestmentService(OpportunityRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public InvestmentCalculation calculate(String opportunityId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Investment amount must be greater than zero");
        }

        Opportunity opportunity = find(opportunityId);
        BigDecimal unitPrice = opportunity.getUnitPrice();

        int requestedUnits = amount.divideToIntegralValue(unitPrice).intValue();
        int unitsAffordable = Math.min(requestedUnits, opportunity.getUnitsLeft());
        BigDecimal totalCost = unitPrice.multiply(BigDecimal.valueOf(unitsAffordable));
        BigDecimal remaining = amount.subtract(totalCost);
        boolean withinInventory = requestedUnits <= opportunity.getUnitsLeft();

        List<String> warnings = new ArrayList<>();
        if (unitsAffordable == 0) {
            warnings.add("Minimum investment is " + money(unitPrice) + " for one unit.");
        }
        if (!withinInventory) {
            warnings.add("Only " + opportunity.getUnitsLeft() + " units remain, so the investment is capped at "
                    + unitsAffordable + " units (" + money(totalCost) + ").");
        }
        if (unitsAffordable > 0 && remaining.signum() > 0) {
            warnings.add(money(remaining) + " would remain uninvested because each unit costs "
                    + money(unitPrice) + ".");
        }

        return new InvestmentCalculation(
                opportunity.getId(),
                opportunity.getName(),
                amount,
                unitPrice,
                unitsAffordable,
                totalCost,
                remaining,
                opportunity.getUnitsLeft(),
                withinInventory,
                warnings
        );
    }

    @Transactional(readOnly = true)
    public ExitConditions exitConditions(String opportunityId) {
        Opportunity opportunity = find(opportunityId);
        String exit = opportunity.getExitDescription();
        String lowerExit = exit.toLowerCase(Locale.ROOT);

        List<String> notes = new ArrayList<>();
        notes.add("Capital is locked for " + opportunity.getLockInMonths()
                + " months from the purchase date.");
        if (lowerExit.contains("no early exit")) {
            notes.add("No early exit is available.");
        }
        if (lowerExit.contains("subject to buyer availability")) {
            notes.add("Resale after the lock-in depends on buyer availability.");
        }
        notes.add("Only the stated exit terms are known; no further process details are available.");

        return new ExitConditions(
                opportunity.getId(),
                opportunity.getName(),
                opportunity.getLockInMonths(),
                exit,
                notes
        );
    }

    @Transactional(readOnly = true)
    public RiskFacts riskFacts(String opportunityId) {
        Opportunity opportunity = find(opportunityId);
        String returnRange = opportunity.getExpectedReturnMin() + "-"
                + opportunity.getExpectedReturnMax() + "%";

        List<String> caveats = new ArrayList<>();
        switch (opportunity.getRisk()) {
            case LOW -> caveats.add("Classified as low risk in the supplied data; this is not a guarantee of returns.");
            case MEDIUM -> caveats.add("Classified as medium risk; expected returns are not guaranteed.");
            case HIGH -> caveats.add("Classified as high risk; capital can be lost.");
        }
        caveats.add("The expected return of " + returnRange + " is not guaranteed.");
        if (opportunity.getExpectedReturnMin() == 0) {
            caveats.add("A 0% outcome is within the stated return range.");
        }
        caveats.add("No capital-protection information is available.");

        return new RiskFacts(
                opportunity.getId(),
                opportunity.getName(),
                opportunity.getRisk().name(),
                returnRange,
                opportunity.getLockInMonths(),
                caveats
        );
    }

    private Opportunity find(String opportunityId) {
        return repository.findById(opportunityId)
                .orElseThrow(() -> new OpportunityNotFoundException(opportunityId));
    }

    private static String money(BigDecimal value) {
        return NumberFormat.getCurrencyInstance(INDIA).format(value);
    }
}
