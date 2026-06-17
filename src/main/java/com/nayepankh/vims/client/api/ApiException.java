package com.nayepankh.vims.client.api;

import com.nayepankh.vims.client.model.ErrorResponse;

/** Thrown for any non-2xx response or transport failure. */
public class ApiException extends Exception {
    private final int status;
    private final ErrorResponse error;

    public ApiException(int status, ErrorResponse error, String rawBody) {
        super(buildMessage(status, error, rawBody));
        this.status = status;
        this.error = error;
    }

    public ApiException(Throwable cause) {
        super("Could not reach the server. Check your connection and try again.\n("
                + cause.getClass().getSimpleName() + ": " + cause.getMessage() + ")", cause);
        this.status = -1;
        this.error = null;
    }

    public int getStatus() {
        return status;
    }

    public ErrorResponse getError() {
        return error;
    }

    /** Whether the server returned per-field validation errors (HTTP 400). */
    public boolean hasFieldErrors() {
        return error != null && error.fieldErrors != null && !error.fieldErrors.isEmpty();
    }

    private static String buildMessage(int status, ErrorResponse error, String rawBody) {
        if (error != null && error.message != null && !error.message.isBlank()) {
            return error.message;
        }
        if (rawBody != null && !rawBody.isBlank()) {
            return "HTTP " + status + ": " + rawBody;
        }
        return "Request failed with HTTP " + status;
    }
}
