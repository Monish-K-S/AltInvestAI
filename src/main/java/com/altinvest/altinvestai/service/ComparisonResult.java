package com.altinvest.altinvestai.service;

import com.altinvest.altinvestai.dto.OpportunityResponse;

import java.util.List;

public record ComparisonResult(
        OpportunityResponse left,
        OpportunityResponse right,
        List<FieldDifference> differences,
        List<String> notes
) {

    public ComparisonResult {
        differences = List.copyOf(differences);
        notes = List.copyOf(notes);
    }

    public record FieldDifference(String field, String leftValue, String rightValue) {
    }
}
