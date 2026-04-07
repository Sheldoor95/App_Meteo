package com.app_meteo.service;

import com.app_meteo.api.WeatherApiClient;
import com.app_meteo.api.WeatherApiException;
import com.app_meteo.model.WheaterData;

import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

/**
 * WeatherService: fornisce dati meteo di esempio con supporto a chiamate API esterne.
 * Best practice applicate:
 * - Input validation (null/empty)
 * - Dataset case-insensitive: tutte le chiavi memorizzate in lowercase
 * - API fallback predefinito se il dataset locale non contiene la città
 * - Gestione errori esplicita e resilienza
 */
public class WeatherService {

    // In-memory dataset di esempio per test (chiavi in lowercase)
    private static final Map<String, WheaterData> SAMPLE_DATA = new HashMap<>();

    static {
        // memorizzare le chiavi in lowercase per rendere la ricerca case-insensitive
        SAMPLE_DATA.put("roma", new WheaterData(22.5, 5.2, 65.0, 0.0, "☀️ Cielo sereno"));
        SAMPLE_DATA.put("milano", new WheaterData(18.0, 3.6, 70.0, 0.1, "⛅ Parzialmente nuvoloso"));
        SAMPLE_DATA.put("napoli", new WheaterData(24.3, 4.1, 60.0, 0.0, "🌤️ Principalmente sereno"));
        SAMPLE_DATA.put("torino", new WheaterData(16.7, 6.4, 75.0, 0.2, "☁️ Nuvoloso"));
        SAMPLE_DATA.put("venezia", new WheaterData(17.9, 7.0, 80.0, 0.5, "🌧️ Pioggia leggera"));
    }

    private final WeatherApiClient apiClient;

    public WeatherService() {
        this(new WeatherApiClient());
    }

    public WeatherService(WeatherApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Restituisce i dati meteo per una città usando il dataset di test in memoria.
     *
     * @param cityName Nome della città da cercare.
     * @return Optional.<WheaterData> con i dati se trovati, Optional.empty() altrimenti.
     * @throws IllegalArgumentException se cityName è null o vuoto.
     *
     * <pre>
     * WeatherService service = new WeatherService();
     * Optional<WheaterData> data = service.getWeatherForCity("Roma");
     * </pre>
     */
    public Optional<WheaterData> getWeatherForCity(String cityName) {
        if (cityName == null) {
            throw new IllegalArgumentException("cityName cannot be null");
        }

        String key = cityName.trim();
        if (key.isEmpty()) {
            throw new IllegalArgumentException("cityName cannot be empty");
        }

        String lowerKey = key.toLowerCase();
        return Optional.ofNullable(SAMPLE_DATA.get(lowerKey));
    }

    /**
     * Richiede dati meteo da API esterna e gestisce fallimenti interni.
     *
     * @param cityName Nome della città da interrogare.
     * @return Optional.<WheaterData> con dati meteo se la chiamata ha successo.
     * @throws IllegalArgumentException se cityName è null o vuoto.
     *
     * <pre>
     * WeatherService service = new WeatherService();
     * Optional<WheaterData> data = service.getWeatherForCityFromApi("Milano");
     * </pre>
     */
    public Optional<WheaterData> getWeatherForCityFromApi(String cityName) {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("cityName cannot be null or empty");
        }

        try {
            return apiClient.getCurrentWeatherForCity(cityName);
        } catch (WeatherApiException e) {
            // Loggare l’errore in un contesto reale usando un framework di logging.
            System.err.printf("API meteo fallita per %s: %s%n", cityName, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Metodo composito: ottiene i dati meteo da API esterna (se abilitato) e fallback locale.
     *
     * @param cityName Nome della città da cui estrarre i dati.
     * @param useApiFallback true per tentare prima l'API e poi il dataset locale.
     * @return Optional.<WheaterData> contenente i dati disponibili.
     *
     * <pre>
     * WeatherService service = new WeatherService();
     * Optional<WheaterData> data = service.getWeatherForCity("Venezia", true);
     * </pre>
     */
    public Optional<WheaterData> getWeatherForCity(String cityName, boolean useApiFallback) {
        Optional<WheaterData> data = Optional.empty();

        if (useApiFallback) {
            data = getWeatherForCityFromApi(cityName);
        }

        if (data.isEmpty()) {
            data = getWeatherForCity(cityName);
        }

        return data;
    }
}
