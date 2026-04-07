package com.app_meteo.integration;

import com.app_meteo.WebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

public class WebServerApiTest {

    private WebServer server;
    private HttpClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new WebServer(0);
        server.start();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void testWeatherApiLocalSource_returnsSampleData() throws Exception {
        String url = String.format("http://localhost:%d/api/weather?city=Roma&source=local", server.getPort());
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode(), "Expected successful HTTP response from /api/weather");
        assertTrue(response.body().contains("\"city\":\"Roma\""), "Expected returned JSON to include the city");
        assertTrue(response.body().contains("\"source\":\"local\""), "Expected the payload to report the source used");
        assertTrue(response.body().contains("\"temperature\":22.5"), "Expected the sample temperature to match the local dataset");
    }
}
