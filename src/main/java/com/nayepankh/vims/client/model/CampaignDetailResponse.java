package com.nayepankh.vims.client.model;

import java.time.LocalDate;

/** Mirrors the backend CampaignDetailResponse DTO. */
public class CampaignDetailResponse {
    public Long id;
    public String title;
    public CampaignType type;
    public String location;
    public LocalDate eventDate;
    public int capacity;
    public CampaignStatus status;
    public String description;
    public int enrolledCount;
    public int spotsRemaining;
}
