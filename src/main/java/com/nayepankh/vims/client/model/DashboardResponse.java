package com.nayepankh.vims.client.model;

import java.util.List;

/** Mirrors the backend DashboardResponse DTO. */
public class DashboardResponse {
    public long activeVolunteerCount;
    public long upcomingCampaignCount;
    public int totalHoursLogged;
    public double averageFillRate;
    public List<TopVolunteer> topVolunteers;

    public static class TopVolunteer {
        public String name;
        public int totalHours;
    }
}
