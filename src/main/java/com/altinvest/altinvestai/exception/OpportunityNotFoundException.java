package com.altinvest.altinvestai.exception;

public class OpportunityNotFoundException extends RuntimeException {

    public OpportunityNotFoundException(String id) {
        super("No opportunity found with id " + id);
    }
}
