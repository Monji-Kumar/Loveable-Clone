package com.monji.loveable.error;

public record ApiFieldError(
        String field,
        String message
) {
}
