package com.mugloar.dragon_bot.exception;

public class MugloarApiException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public MugloarApiException(int statusCode, String responseBody) {
        super("Mugloar API error (HTTP %d): %s".formatted(statusCode, responseBody));
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public int getStatusCode() {
        return statusCode;
    }
}

