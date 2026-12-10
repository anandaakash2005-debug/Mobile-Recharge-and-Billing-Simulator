package com.recharge.api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recharge.model.BillDto;
import com.recharge.model.PlanDto;

/** The ONLY class that talks to the Spring Boot backend (INTEGRATION of frontend and backend). */
public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080/api";

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public List<String> getOperators() throws ApiException {
        String body = send(HttpRequest.newBuilder(URI.create(BASE_URL + "/operators")).GET().build());
        return parse(body, new TypeReference<List<String>>() { });
    }

    public List<PlanDto> getPlans(String operator) throws ApiException {
        String url = BASE_URL + "/plans?operator=" + URLEncoder.encode(operator, StandardCharsets.UTF_8);
        String body = send(HttpRequest.newBuilder(URI.create(url)).GET().build());
        return parse(body, new TypeReference<List<PlanDto>>() { });
    }

    public BillDto recharge(String name, String mobile, int planId, String coupon) throws ApiException {
        try {
            String json = mapper.writeValueAsString(
                    Map.of("name", name, "mobile", mobile, "planId", planId, "coupon", coupon));
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + "/recharge"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            return parse(send(request), new TypeReference<BillDto>() { });
        } catch (JsonProcessingException e) {
            throw new ApiException("Could not prepare the request.");
        }
    }

    /** mobile can be empty to get the full history. */
    public List<BillDto> getHistory(String mobile) throws ApiException {
        String url = BASE_URL + "/history";
        if (mobile != null && !mobile.isBlank()) {
            url += "?mobile=" + URLEncoder.encode(mobile, StandardCharsets.UTF_8);
        }
        String body = send(HttpRequest.newBuilder(URI.create(url)).GET().build());
        return parse(body, new TypeReference<List<BillDto>>() { });
    }

    // ---------- helpers ----------

    private String send(HttpRequest request) throws ApiException {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new ApiException(extractError(response.body(), response.statusCode()));
            }
            return response.body();
        } catch (IOException e) {
            throw new ApiException("Cannot reach the server. Is the backend running on port 8080?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request was interrupted.");
        }
    }

    private <T> T parse(String json, TypeReference<T> type) throws ApiException {
        try {
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new ApiException("Unexpected response from the server.");
        }
    }

    private String extractError(String body, int status) {
        try {
            Map<?, ?> map = mapper.readValue(body, Map.class);
            Object error = map.get("error");
            if (error != null) {
                return error.toString();
            }
        } catch (Exception ignored) {
            // fall through to the default message
        }
        return "Request failed (HTTP " + status + ").";
    }
}
