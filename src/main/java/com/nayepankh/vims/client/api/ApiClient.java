package com.nayepankh.vims.client.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.nayepankh.vims.client.model.*;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Typed wrapper around the NayePankh VIMS REST API. Every method performs a
 * blocking HTTP call and is intended to be invoked from a background thread
 * (see {@link com.nayepankh.vims.client.util.SwingAsync}).
 */
public class ApiClient {

    private final HttpClient http;
    private final ObjectMapper mapper;
    private final String baseUrl;

    public ApiClient() {
        this.baseUrl = resolveBaseUrl();
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(60))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.mapper = new ObjectMapper()
                .findAndRegisterModules()
                .setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    // ---------------------------------------------------------------- Dashboard

    public DashboardResponse getDashboard() throws ApiException {
        return request("GET", "/dashboard/summary", null, type(DashboardResponse.class));
    }

    // --------------------------------------------------------------- Volunteers

    public Page<VolunteerResponse> listVolunteers(int page, int size, String city,
                                                  String skill, VolunteerStatus status) throws ApiException {
        Map<String, String> q = new HashMap<>();
        q.put("page", String.valueOf(page));
        q.put("size", String.valueOf(size));
        if (city != null && !city.isBlank()) q.put("city", city.trim());
        if (skill != null && !skill.isBlank()) q.put("skill", skill.trim());
        if (status != null) q.put("status", status.name());
        return request("GET", "/volunteers" + query(q), null, pageType(VolunteerResponse.class));
    }

    public VolunteerResponse getVolunteer(long id) throws ApiException {
        return request("GET", "/volunteers/" + id, null, type(VolunteerResponse.class));
    }

    public VolunteerResponse createVolunteer(String name, String email, String phone,
                                             String city, String skills) throws ApiException {
        return request("POST", "/volunteers", volunteerBody(name, email, phone, city, skills),
                type(VolunteerResponse.class));
    }

    public VolunteerResponse updateVolunteer(long id, String name, String email, String phone,
                                             String city, String skills) throws ApiException {
        return request("PUT", "/volunteers/" + id, volunteerBody(name, email, phone, city, skills),
                type(VolunteerResponse.class));
    }

    public VolunteerResponse updateVolunteerStatus(long id, VolunteerStatus status) throws ApiException {
        return request("PATCH", "/volunteers/" + id + "/status", Map.of("status", status.name()),
                type(VolunteerResponse.class));
    }

    public VolunteerSummaryResponse getVolunteerSummary(long id) throws ApiException {
        return request("GET", "/volunteers/" + id + "/summary", null, type(VolunteerSummaryResponse.class));
    }

    public Page<EnrollmentResponse> listVolunteerCampaigns(long id, int page, int size) throws ApiException {
        return request("GET", "/volunteers/" + id + "/campaigns" + query(Map.of(
                "page", String.valueOf(page), "size", String.valueOf(size))),
                null, pageType(EnrollmentResponse.class));
    }

    // ---------------------------------------------------------------- Campaigns

    public Page<CampaignResponse> listCampaigns(int page, int size, CampaignStatus status,
                                                CampaignType campType, Boolean upcoming) throws ApiException {
        Map<String, String> q = new HashMap<>();
        q.put("page", String.valueOf(page));
        q.put("size", String.valueOf(size));
        if (status != null) q.put("status", status.name());
        if (campType != null) q.put("type", campType.name());
        if (upcoming != null && upcoming) q.put("upcoming", "true");
        return request("GET", "/campaigns" + query(q), null, pageType(CampaignResponse.class));
    }

    public CampaignDetailResponse getCampaign(long id) throws ApiException {
        return request("GET", "/campaigns/" + id, null, type(CampaignDetailResponse.class));
    }

    public CampaignResponse createCampaign(String title, CampaignType campType, String location,
                                           LocalDate eventDate, int capacity, String description) throws ApiException {
        return request("POST", "/campaigns",
                campaignBody(title, campType, location, eventDate, capacity, description),
                type(CampaignResponse.class));
    }

    public CampaignResponse updateCampaign(long id, String title, CampaignType campType, String location,
                                           LocalDate eventDate, int capacity, String description) throws ApiException {
        return request("PUT", "/campaigns/" + id,
                campaignBody(title, campType, location, eventDate, capacity, description),
                type(CampaignResponse.class));
    }

    public CampaignResponse updateCampaignStatus(long id, CampaignStatus status) throws ApiException {
        return request("PATCH", "/campaigns/" + id + "/status", Map.of("status", status.name()),
                type(CampaignResponse.class));
    }

    public Page<EnrollmentResponse> listCampaignVolunteers(long id, int page, int size) throws ApiException {
        return request("GET", "/campaigns/" + id + "/volunteers" + query(Map.of(
                "page", String.valueOf(page), "size", String.valueOf(size))),
                null, pageType(EnrollmentResponse.class));
    }

    public CampaignReportResponse getCampaignReport(long id) throws ApiException {
        return request("GET", "/campaigns/" + id + "/report", null, type(CampaignReportResponse.class));
    }

    // -------------------------------------------------------------- Enrollments

    public EnrollmentResponse createEnrollment(long volunteerId, long campaignId) throws ApiException {
        return request("POST", "/enrollments",
                Map.of("volunteerId", volunteerId, "campaignId", campaignId),
                type(EnrollmentResponse.class));
    }

    public EnrollmentResponse updateAttendance(long enrollmentId, EnrollmentStatus status,
                                               int hoursLogged) throws ApiException {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status.name());
        body.put("hoursLogged", hoursLogged);
        return request("PATCH", "/enrollments/" + enrollmentId + "/attendance", body,
                type(EnrollmentResponse.class));
    }

    public void cancelEnrollment(long enrollmentId) throws ApiException {
        request("DELETE", "/enrollments/" + enrollmentId, null, null);
    }

    // ------------------------------------------------------------------ Helpers

    private Map<String, Object> volunteerBody(String name, String email, String phone,
                                              String city, String skills) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("phone", phone);
        body.put("city", city);
        body.put("skills", skills);
        return body;
    }

    private Map<String, Object> campaignBody(String title, CampaignType campType, String location,
                                             LocalDate eventDate, int capacity, String description) {
        Map<String, Object> body = new HashMap<>();
        body.put("title", title);
        body.put("type", campType == null ? null : campType.name());
        body.put("location", location);
        body.put("eventDate", eventDate == null ? null : eventDate.toString());
        body.put("capacity", capacity);
        body.put("description", description);
        return body;
    }

    private JavaType type(Class<?> clazz) {
        return mapper.getTypeFactory().constructType(clazz);
    }

    private JavaType pageType(Class<?> elementClass) {
        return mapper.getTypeFactory().constructParametricType(Page.class, elementClass);
    }

    private String query(Map<String, String> params) {
        if (params.isEmpty()) return "";
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            parts.add(enc(e.getKey()) + "=" + enc(e.getValue()));
        }
        return "?" + String.join("&", parts);
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    private <T> T request(String method, String path, Object body, JavaType responseType) throws ApiException {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(60))
                    .header("Accept", "application/json");

            if (body != null) {
                String json = mapper.writeValueAsString(body);
                b.header("Content-Type", "application/json")
                        .method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
            } else {
                b.method(method, HttpRequest.BodyPublishers.noBody());
            }

            HttpResponse<String> resp = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
            int sc = resp.statusCode();

            if (sc >= 200 && sc < 300) {
                if (responseType == null || resp.body() == null || resp.body().isBlank()) {
                    return null;
                }
                return mapper.readValue(resp.body(), responseType);
            }
            throw new ApiException(sc, parseError(resp.body()), resp.body());
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new ApiException(e);
        }
    }

    private ErrorResponse parseError(String body) {
        if (body == null || body.isBlank()) return null;
        try {
            return mapper.readValue(body, ErrorResponse.class);
        } catch (IOException e) {
            return null;
        }
    }

    private static String resolveBaseUrl() {
        String override = System.getProperty("api.base.url");
        if (override != null && !override.isBlank()) {
            return stripTrailingSlash(override.trim());
        }
        Properties props = new Properties();
        try (InputStream in = ApiClient.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                props.load(in);
                String url = props.getProperty("api.base.url");
                if (url != null && !url.isBlank()) {
                    return stripTrailingSlash(url.trim());
                }
            }
        } catch (IOException ignored) {
            // fall through to default
        }
        return "http://localhost:8080/api/v1";
    }

    private static String stripTrailingSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
