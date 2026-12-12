package com.altinvest.altinvestai.exception;

import java.util.UUID;

public class SessionNotFoundException extends RuntimeException {

    public SessionNotFoundException(UUID sessionId) {
        super("No conversation found with id " + sessionId);
    }
}
