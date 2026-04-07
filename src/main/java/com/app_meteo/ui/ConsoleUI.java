package com.app_meteo.ui;

import com.app_meteo.service.WeatherService;
import com.app_meteo.model.WheaterData;
import com.app_meteo.service.DataNotFoundException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ConsoleUI: layer di presentazione a riga di comando.
 *
 * Best practice applicate:
 * - non hardcodare i dati nel body del metodo, estrarre in costante o
 * configurazione.
 * - gestire errori e input erronei senza interrompere l’esecuzione di tutte le
 * città.
 * - supportare override da environment/config via System property.
 */
public class ConsoleUI {

    private static final List<String> DEFAULT_CITIES = List.of("Roma", "Milano", "Napoli", "Torino", "Venezia",
            "Firenze");

    private final WeatherService service;

    public ConsoleUI() {
        this(new WeatherService());
    }

    public ConsoleUI(WeatherService service) {
        this.service = service;
    }

    /**
     * Stampa dati meteo per la lista di default o configurata via property/env.
     *
     * <pre>
     * ConsoleUI ui = new ConsoleUI();
     * ui.showDefaultCities();
     * </pre>
     */
    public void showDefaultCities() {
        List<String> cities = getConfiguredCities();
        showCitiesWeather(cities);
    }

    /**
     * Legge la lista di città da system property (weather.cities)
     * o da variabile d'ambiente (WEATHER_CITIES), con fallback a DEFAULT_CITIES.
     *
     * @return lista di città da visualizzare.
     */
    protected List<String> getConfiguredCities() {
        String citiesProperty = System.getProperty("weather.cities");
        if (citiesProperty == null || citiesProperty.isBlank()) {
            citiesProperty = System.getenv("WEATHER_CITIES");
        }

        if (citiesProperty == null || citiesProperty.isBlank()) {
            return DEFAULT_CITIES;
        }

        List<String> configured = Arrays.stream(citiesProperty.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());

        return configured.isEmpty() ? DEFAULT_CITIES : configured;
    }

    /**
     * Mostra i dati meteo per una lista definita di città.
     *
     * @param cities Lista di città. Ignora voci null o vuote.
     *
     *               <pre>
     *               ConsoleUI ui = new ConsoleUI();
     *               ui.showCitiesWeather(List.of("Roma", "Firenze"));
     *               </pre>
     */
    public void showCitiesWeather(List<String> cities) {
        if (cities == null || cities.isEmpty()) {
            System.out.println("Nessuna città da visualizzare.");
            return;
        }

        for (String city : cities) {
            if (city == null || city.isBlank()) {
                continue; // saltare voci vuote per stabilità
            }

            try {
                Optional<WheaterData> optionalData = service.getWeatherForCity(city, true);
                WheaterData data = optionalData
                        .orElseThrow(() -> new DataNotFoundException("Nessun dato per: " + city));
                // In ConsoleUI.showCitiesWeather(), stampare i dati meteo in modo leggibile, ad
                // esempio:
                System.out.println("=== Dati Meteo per " + city + " ===");
                System.out.printf("Temperatura: %.1f°C%n", data.getTemperature());
                System.out.printf("Velocità vento: %.1f m/s%n", data.getWindSpeed());
                System.out.printf("Umidità: %.1f%%%n", data.getHumidity());
                System.out.printf("Precipitazioni: %.1f mm%n", data.getPrecipitation());
                System.out.printf("Condizioni: %s%n", data.getDescription());
                System.out.println("---");
            } catch (DataNotFoundException e) {
                System.out.printf("%s: Dati non disponibili (dataset locale/API)\n", city);
            } catch (IllegalArgumentException e) {
                System.out.printf("%s: Input errato: %s\n", city, e.getMessage());
            } catch (Exception e) {
                System.out.printf("%s: Errore inatteso: %s\n", city, e.getMessage());
            }
        }
    }
}
