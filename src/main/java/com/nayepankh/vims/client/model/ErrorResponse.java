package com.nayepankh.vims.client.model;

import java.time.Instant;
import java.util.Map;

/** Mirrors the backend ErrorResponse DTO. */
public class ErrorResponse {
    public Instant timestamp;
    public int status;
    public String error;
    public String message;
    public String path;
    public Map<String, String> fieldErrors;
}
