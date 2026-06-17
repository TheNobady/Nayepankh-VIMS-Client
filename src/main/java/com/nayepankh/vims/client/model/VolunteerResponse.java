package com.nayepankh.vims.client.model;

import java.time.Instant;

/** Mirrors the backend VolunteerResponse DTO. */
public class VolunteerResponse {
    public Long id;
    public String name;
    public String email;
    public String phone;
    public String city;
    public String skills;
    public VolunteerStatus status;
    public Instant joinedAt;

    @Override
    public String toString() {
        return name + " (#" + id + ")";
    }
}
