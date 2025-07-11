package com.drone.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ElevationService {

    private static final String API_KEY = "AIzaSyD_IRMb05mGbA0LX8BzV0_PIXUEhwJFhCA";
    private static final String BASE_URL = "https://maps.googleapis.com/maps/api/elevation/json";

    public Double getElevation(double latitude, double longitude) {
        String url = BASE_URL + "?locations=" + latitude + "," + longitude + "&key=" + API_KEY;

        RestTemplate restTemplate = new RestTemplate();
        try {
            String json = restTemplate.getForObject(url, String.class);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
            JsonNode results = root.get("results");

            if (results != null && results.size() > 0) {
                return results.get(0).get("elevation").asDouble();  // 단위: 미터
            } else {
                System.out.println("Elevation 결과 없음: " + json);
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}