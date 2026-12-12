package com.altinvest.altinvestai.service;

import java.util.List;

public record ExitConditions(
        String opportunityId,
        String name,
        int lockInMonths,
        String exit,
        List<String> notes
) {

    public ExitConditions {
        notes = List.copyOf(notes);
    }
}
