package com.app_meteo.integration;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.SocketPolicy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

public class GeocodingWeatherIntegrationTest {

    private MockWebServer mockWebServer;
    private HttpClient client;

    @BeforeEach
    void setup() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testHappyPath_geocodingAndWeather() throws Exception {
        // Geocoding response -> returns coords for Roma
        String geocodingJson = "{ \"results\": [ { \"latitude\": 41.8947, \"longitude\": 12.4853 } ] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        // Weather response -> returns temperature, wind, humidity, precipitation, weather_code
        String weatherJson = "{ \"current\": { \"temperature_2m\": 22.5, \"windspeed_10m\": 5.2, \"relative_humidity_2m\": 65.0, \"precipitation\": 0.0, \"weather_code\": 0 } }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(weatherJson));

        String baseUrl = mockWebServer.url("/").toString();

        // Call geocoding endpoint
        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/search?name=Roma&count=1&format=json"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());
        assertTrue(geoResp.body().contains("latitude"));

        // Extract lat/lon primitive parsing (naive)
        assertTrue(geoResp.body().contains("41.8947"));

        // Call weather endpoint
        HttpRequest weatherReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/forecast?latitude=41.8947&longitude=12.4853&current=temperature_2m,relative_humidity_2m,windspeed_10m,precipitation,weather_code"))
                .GET()
                .build();

        HttpResponse<String> weatherResp = client.send(weatherReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, weatherResp.statusCode());
        assertTrue(weatherResp.body().contains("current"));
        assertTrue(weatherResp.body().contains("22.5"));
        assertTrue(weatherResp.body().contains("65.0"));
        assertTrue(weatherResp.body().contains("0.0"));
    }

    @Test
    void testGeocodingNotFound_returnsEmptyResults() throws Exception {
        String geocodingJson = "{ \"results\": [] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/search?name=UnknownCity&count=1&format=json"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());
        assertTrue(geoResp.body().contains("results"));
        assertTrue(geoResp.body().contains("[]"));
    }

    @Test
    void testWeatherServerError_returns500() throws Exception {
        // Geocoding returns coords
        String geocodingJson = "{ \"results\": [ { \"latitude\": 41.8947, \"longitude\": 12.4853 } ] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        // Weather returns 500
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("Internal Server Error"));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/search?name=Roma&count=1&format=json"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());

        HttpRequest weatherReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/forecast?latitude=41.8947&longitude=12.4853&current=temperature_2m,relative_humidity_2m,windspeed_10m,precipitation"))
                .GET()
                .build();

        HttpResponse<String> weatherResp = client.send(weatherReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(500, weatherResp.statusCode());
    }

    @Test
    void testWeatherTimeout_throwsHttpTimeoutException() {
        // Geocoding returns coords
        String geocodingJson = "{ \"results\": [ { \"latitude\": 41.8947, \"longitude\": 12.4853 } ] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        // Weather: server does not respond (simulates hung server)
        mockWebServer.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/search?name=Roma&count=1&format=json"))
                .GET()
                .build();

        try {
            HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, geoResp.statusCode());
        } catch (Exception e) {
            fail("Geocoding request failed unexpectedly: " + e.getMessage());
        }

        // Build a request with a short timeout to trigger HttpTimeoutException
        HttpRequest weatherReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "v1/forecast?latitude=41.8947&longitude=12.4853&current=temperature_2m,relative_humidity_2m,windspeed_10m,precipitation"))
                .timeout(Duration.ofSeconds(1))
                .GET()
                .build();

        assertThrows(java.net.http.HttpTimeoutException.class, () -> {
            client.send(weatherReq, HttpResponse.BodyHandlers.ofString());
        });
    }
}
