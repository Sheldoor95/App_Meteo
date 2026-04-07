package com.app_meteo.api;

import com.app_meteo.model.WheaterData;
import com.app_meteo.util.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

/**
 * WeatherApiClient: client HTTP per geocoding + meteo.
 *
 * Best practice implementate:
 * - Use HttpClient singleton e timeout espliciti
 * - Configurazione tramite baseUrl (per mock e real API)
 * - Error handling con eccezione specifica
 * - Parsing JSON tramite JsonParser minimale (senza librerie esterne runtime)
 */
public class WeatherApiClient {

    private static final String DEFAULT_BASE_URL = System.getenv("WEATHER_BASE_URL") != null ? System.getenv("WEATHER_BASE_URL") : "https://api.open-meteo.com";
    private static final String DEFAULT_GEOCODING_BASE_URL = System.getenv("GEOCODING_BASE_URL") != null ? System.getenv("GEOCODING_BASE_URL") : "https://geocoding-api.open-meteo.com";
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(5);

    private final HttpClient httpClient;
    private final String baseUrl;
    private final String geocodingBaseUrl;

    /**
     * Costruttore di default con URL Open-Meteo.
     */
    public WeatherApiClient() {
        this(DEFAULT_BASE_URL, DEFAULT_GEOCODING_BASE_URL);
    }

    /**
     * Costruttore con baseUrl personalizzata per weather, geocoding usa default.
     *
     * @param baseUrl URL base per l'API weather.
     */
    public WeatherApiClient(String baseUrl) {
        this(baseUrl, DEFAULT_GEOCODING_BASE_URL);
    }

    /**
     * Costruttore con baseUrl personalizzata per weather e geocoding.
     *
     * @param baseUrl URL base per l'API weather (es. "https://api.open-meteo.com").
     * @param geocodingBaseUrl URL base per l'API geocoding (es. "https://geocoding-api.open-meteo.com").
     */
    public WeatherApiClient(String baseUrl, String geocodingBaseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl non può essere null/vuoto");
        }
        if (geocodingBaseUrl == null || geocodingBaseUrl.isBlank()) {
            throw new IllegalArgumentException("geocodingBaseUrl non può essere null/vuoto");
        }
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.geocodingBaseUrl = geocodingBaseUrl.endsWith("/") ? geocodingBaseUrl.substring(0, geocodingBaseUrl.length() - 1) : geocodingBaseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(DEFAULT_TIMEOUT)
                .build();
    }

    /**
     * Esegue una chiamata all'API di geocoding per ottenere latitudine e longitudine.
     *
     * @param cityName Nome della città da geocodificare (es. "Roma").
     * @return Optional.<WeatherApiClient.Coordinates> contenente le coordinate se la città viene trovata.
     * @throws IllegalArgumentException se cityName è null o vuoto.
     * @throws WeatherApiException in caso di errore di rete o risposta API non 200.
     *
     * <pre>
     * WeatherApiClient client = new WeatherApiClient();
     * Optional<WeatherApiClient.Coordinates> coords = client.geocodeCity("Roma");
     * </pre>
     */
    public Optional<Coordinates> geocodeCity(String cityName) throws WeatherApiException {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("cityName non può essere null/vuoto");
        }

        String encoded = URLEncoder.encode(cityName.trim(), StandardCharsets.UTF_8);
        String uri = geocodingBaseUrl + "/v1/search?name=" + encoded + "&count=1&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .timeout(DEFAULT_TIMEOUT)
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new WeatherApiException("Geocoding API response code: " + response.statusCode());
            }
            return JsonParser.parseCoordinates(response.body());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("Errore nella chiamata a geocoding", e);
        }
    }

    /**
     * Richiede le condizioni meteo correnti dato un set di coordinate.
     *
     * @param coordinates Coordinate geografiche (latitudine/longitudine).
     * @return Optional.<WheaterData> con i dati meteo correnti se disponibili.
     * @throws IllegalArgumentException se le coordinate sono null.
     * @throws WeatherApiException se la chiamata API fallisce o restituisce codice non 200.
     *
     * <pre>
     * WeatherApiClient client = new WeatherApiClient();
     * Optional<WheaterData> weather = client.getWeatherForCoordinates(new WeatherApiClient.Coordinates(41.9, 12.5));
     * </pre>
     */
    public Optional<WheaterData> getWeatherForCoordinates(Coordinates coordinates) throws WeatherApiException {
        if (coordinates == null) {
            throw new IllegalArgumentException("coordinates non può essere null");
        }

        String uri = String.format("%s/v1/forecast?latitude=%s&longitude=%s&current=temperature_2m,relative_humidity_2m,windspeed_10m,precipitation,weather_code",
                baseUrl,
                coordinates.getLatitude(),
                coordinates.getLongitude());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .timeout(DEFAULT_TIMEOUT)
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new WeatherApiException("Weather API response code: " + response.statusCode());
            }
            return JsonParser.parseCurrentWeather(response.body());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("Errore nella chiamata al meteo", e);
        }
    }

    /**
     * Combina geocoding e meteo per ottenere i dati correnti di una città.
     *
     * @param cityName Nome della città (es. "Milano").
     * @return Optional.<WheaterData> con dati meteo se geocoding e chiamata weather hanno successo.
     * @throws IllegalArgumentException se cityName è null o vuoto.
     * @throws WeatherApiException se uno dei passaggi API fallisce.
     *
     * <pre>
     * WeatherApiClient client = new WeatherApiClient();
     * Optional<WheaterData> data = client.getCurrentWeatherForCity("Napoli");
     * </pre>
     */
    public Optional<WheaterData> getCurrentWeatherForCity(String cityName) throws WeatherApiException {
        Optional<Coordinates> coords = geocodeCity(cityName);
        if (coords.isEmpty()) {
            return Optional.empty();
        }
        return getWeatherForCoordinates(coords.get());
    }

    public static class Coordinates {
        private final double latitude;
        private final double longitude;

        public Coordinates(double latitude, double longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public double getLatitude() {
            return latitude;
        }

        public double getLongitude() {
            return longitude;
        }
    }
}

