package com.monji.loveable.error.exceptions;

public class DailyLimitExceedException extends RuntimeException {
    public DailyLimitExceedException(int limit) {
        super("Daily Limit of " + limit + " message(s) reached. Try again tomorrow");
    }
}
