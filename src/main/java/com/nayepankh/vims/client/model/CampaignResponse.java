package com.nayepankh.vims.client.model;

import java.time.LocalDate;

/** Mirrors the backend CampaignResponse DTO. */
public class CampaignResponse {
    public Long id;
    public String title;
    public CampaignType type;
    public String location;
    public LocalDate eventDate;
    public int capacity;
    public CampaignStatus status;
    public String description;

    @Override
    public String toString() {
        return title + " (#" + id + ")";
    }
}
