package com.nayepankh.vims.client.model;

/** Mirrors the backend CampaignReportResponse DTO. */
public class CampaignReportResponse {
    public Long campaignId;
    public String title;
    public int registeredCount;
    public int attendedCount;
    public int noShowCount;
    public int totalHours;
}
