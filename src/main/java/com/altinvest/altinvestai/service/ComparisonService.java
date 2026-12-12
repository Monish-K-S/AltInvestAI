package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.dto.OpportunityResponse;
import com.altinvest.altinvestai.entity.Opportunity;
import com.altinvest.altinvestai.exception.OpportunityNotFoundException;
import com.altinvest.altinvestai.repository.OpportunityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ComparisonService {

    private final OpportunityRepository repository;

    public ComparisonService(OpportunityRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public ComparisonResult compare(String leftId, String rightId) {
        if (leftId.equals(rightId)) {
            throw new IllegalArgumentException("Choose two different opportunities to compare");
        }

        Opportunity left = find(leftId);
        Opportunity right = find(rightId);
        OpportunityResponse leftResponse = OpportunityResponse.from(left);
        OpportunityResponse rightResponse = OpportunityResponse.from(right);

        List<ComparisonResult.FieldDifference> differences = List.of(
                new ComparisonResult.FieldDifference("unitPrice",
                        leftResponse.unitPrice().toPlainString(),
                        rightResponse.unitPrice().toPlainString()),
                new ComparisonResult.FieldDifference("returnRange",
                        leftResponse.returnRange(),
                        rightResponse.returnRange()),
                new ComparisonResult.FieldDifference("risk",
                        leftResponse.risk(),
                        rightResponse.risk()),
                new ComparisonResult.FieldDifference("lockInMonths",
                        String.valueOf(leftResponse.lockInMonths()),
                        String.valueOf(rightResponse.lockInMonths())),
                new ComparisonResult.FieldDifference("unitsLeft",
                        String.valueOf(leftResponse.unitsLeft()),
                        String.valueOf(rightResponse.unitsLeft()))
        );

        List<String> notes = new ArrayList<>();
        int lockInDifference = left.getLockInMonths() - right.getLockInMonths();
        if (lockInDifference != 0) {
            notes.add(left.getId() + " has a " + Math.abs(lockInDifference) + "-month "
                    + (lockInDifference < 0 ? "shorter" : "longer") + " lock-in than " + right.getId() + ".");
        }
        if (left.getRisk() != right.getRisk()) {
            notes.add(left.getId() + " is classified " + left.getRisk().name().toLowerCase()
                    + " risk, compared with " + right.getRisk().name().toLowerCase()
                    + " risk for " + right.getId() + ".");
        }

        return new ComparisonResult(leftResponse, rightResponse, differences, notes);
    }

    private Opportunity find(String opportunityId) {
        return repository.findById(opportunityId)
                .orElseThrow(() -> new OpportunityNotFoundException(opportunityId));
    }
}
