package com.nayepankh.vims.client.model;

import java.time.Instant;

/** Mirrors the backend EnrollmentResponse DTO. */
public class EnrollmentResponse {
    public Long id;
    public Long volunteerId;
    public String volunteerName;
    public Long campaignId;
    public String campaignTitle;
    public EnrollmentStatus status;
    public int hoursLogged;
    public Instant enrolledAt;
}
