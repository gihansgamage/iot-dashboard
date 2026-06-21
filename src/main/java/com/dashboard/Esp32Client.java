package com.dashboard;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class Esp32Client {
    private final String esp32Url;
    private final HttpClient httpClient;

    public Esp32Client(String ipAddress) {
        this.esp32Url = "http://" + ipAddress + "/api/data";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
    }

    public SensorData fetchData() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(esp32Url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return parseJson(response.body());
        } else {
            throw new RuntimeException("HTTP Server Error Code: " + response.statusCode());
        }
    }

    private SensorData parseJson(String json) {
        double temp = Double.parseDouble(extractValue(json, "temperature"));
        double humidity = Double.parseDouble(extractValue(json, "humidity"));
        boolean doorOpen = Boolean.parseBoolean(extractValue(json, "doorOpen"));
        boolean fanOn = Boolean.parseBoolean(extractValue(json, "fanOn"));
        return new SensorData(temp, humidity, doorOpen, fanOn);
    }

    private String extractValue(String json, String key) {
        String pattern = "\"" + key + "\":";
        int start = json.indexOf(pattern) + pattern.length();
        int end = json.indexOf(",", start);
        if (end == -1) end = json.indexOf("}", start);
        return json.substring(start, end).trim().replace("\"", "");
    }
}