package com.app_meteo.service;

import com.app_meteo.model.WheaterData;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherServiceTest {

    private final WeatherService service = new WeatherService();

    @Test
    void testGetWeatherForCity_presentCaseInsensitiveAndTrim() {
        // Caso normale: "Roma" presente nel SAMPLE_DATA
        Optional<WheaterData> opt1 = service.getWeatherForCity("Roma");
        assertTrue(opt1.isPresent(), "Expected weather data for 'Roma'");

        WheaterData data = opt1.get();
        assertEquals(22.5, data.getTemperature(), 0.001, "Temperature mismatch");
        assertEquals(5.2, data.getWindSpeed(), 0.001, "Wind speed mismatch");
        assertEquals(65.0, data.getHumidity(), 0.001, "Humidity mismatch");
        assertEquals(0.0, data.getPrecipitation(), 0.001, "Precipitation mismatch");
        assertNotNull(data.getDescription(), "Description should not be null");

        // Verifica case-insensitive e trimming
        Optional<WheaterData> opt2 = service.getWeatherForCity("  roMa  ");
        assertTrue(opt2.isPresent(), "Expected weather data for '  roMa  ' (trim + case-insensitive)");
    }

    @Test
    void testGetWeatherForCity_notPresent() {
        // Firenze non è presente nello SAMPLE_DATA di default: si aspetta Optional.empty()
        Optional<WheaterData> opt = service.getWeatherForCity("Firenze");
        assertFalse(opt.isPresent(), "Expected no data for 'Firenze' in sample dataset");
    }

    @Test
    void testGetWeatherForCity_nullInput() {
        // Input null -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> service.getWeatherForCity(null),
                "Expected IllegalArgumentException for null input");
    }

    @Test
    void testGetWeatherForCity_emptyInput() {
        // Input vuoto (solo spazi) -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> service.getWeatherForCity("   "),
                "Expected IllegalArgumentException for empty input");
    }
}
