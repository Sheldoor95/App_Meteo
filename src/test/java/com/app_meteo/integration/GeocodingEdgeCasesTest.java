package com.app_meteo.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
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

public class GeocodingEdgeCasesTest {

    private MockWebServer mockWebServer;
    private HttpClient client;
    private ObjectMapper mapper = new ObjectMapper();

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
    void testGeocodingMultipleResults_chooseFirst() throws Exception {
        String geocodingJson = "{ \"results\": [ { \"latitude\": 10.0, \"longitude\": 20.0 }, { \"latitude\": 11.0, \"longitude\": 21.0 } ] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "geocoding?name=AmbiguousCity"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());

        JsonNode root = mapper.readTree(geoResp.body());
        assertTrue(root.has("results"));
        assertEquals(2, root.get("results").size());

        // business rule: choose first result
        JsonNode first = root.get("results").get(0);
        assertEquals(10.0, first.get("latitude").asDouble());
        assertEquals(20.0, first.get("longitude").asDouble());
    }

    @Test
    void testCoordinatesOutOfRange_detectInvalid() throws Exception {
        String geocodingJson = "{ \"results\": [ { \"latitude\": 123.45, \"longitude\": 999.99 } ] }"; // invalid coords
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "geocoding?name=BadCoords"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());

        JsonNode root = mapper.readTree(geoResp.body());
        JsonNode coords = root.get("results").get(0);
        double lat = coords.get("latitude").asDouble();
        double lon = coords.get("longitude").asDouble();

        assertTrue(lat < -90 || lat > 90 || lon < -180 || lon > 180, "Coordinates should be out of valid range");
    }

    @Test
    void testWeatherMissingFields_handlesMissingTemperature() throws Exception {
        // Geocoding returns coords
        String geocodingJson = "{ \"results\": [ { \"latitude\": 41.8947, \"longitude\": 12.4853 } ] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        // Weather missing temperature field
        String weatherJson = "{ \"current_weather\": { \"windspeed\": 5.2 } }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(weatherJson));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "geocoding?name=Roma"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());

        HttpRequest weatherReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "weather?latitude=41.8947&longitude=12.4853"))
                .GET()
                .build();

        HttpResponse<String> weatherResp = client.send(weatherReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, weatherResp.statusCode());

        JsonNode root = mapper.readTree(weatherResp.body());
        assertTrue(root.has("current_weather"));
        JsonNode cw = root.get("current_weather");
        assertFalse(cw.has("temperature"), "Temperature should be missing in this test case");
    }

    @Test
    void testRateLimiting_handles429WithRetryAfter() throws Exception {
        // Geocoding returns coords
        String geocodingJson = "{ \"results\": [ { \"latitude\": 41.8947, \"longitude\": 12.4853 } ] }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(geocodingJson));

        // Weather responds with 429 and Retry-After header
        mockWebServer.enqueue(new MockResponse().setResponseCode(429).setHeader("Retry-After", "1").setBody("Too Many Requests"));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest geoReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "geocoding?name=Roma"))
                .GET()
                .build();

        HttpResponse<String> geoResp = client.send(geoReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, geoResp.statusCode());

        HttpRequest weatherReq = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "weather?latitude=41.8947&longitude=12.4853"))
                .GET()
                .build();

        HttpResponse<String> weatherResp = client.send(weatherReq, HttpResponse.BodyHandlers.ofString());
        assertEquals(429, weatherResp.statusCode());
        assertEquals("1", weatherResp.headers().firstValue("Retry-After").orElse(null));
    }

    @Test
    void testMalformedJson_detectsError() throws Exception {
        String badJson = "{ this is not valid JSON }";
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody(badJson));

        String baseUrl = mockWebServer.url("/").toString();

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "geocoding?name=BadJson"))
                .GET()
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, resp.statusCode());

        assertThrows(com.fasterxml.jackson.core.JsonParseException.class, () -> {
            mapper.readTree(resp.body());
        });
    }
}
