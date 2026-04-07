package com.app_meteo.util;

import com.app_meteo.api.WeatherApiClient;
import com.app_meteo.model.WheaterData;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * JsonParser: parser minimale per JSON responsi meteo/geocoding.
 * Si evita l’uso di dipendenze runtime per mantenere il progetto leggero.
 * In un contesto reale usare una libreria dedicata (Jackson/Gson).
 */
public class JsonParser {

    private static final Pattern LATITUDE_PATTERN = Pattern.compile("\"latitude\"\\s*:\\s*([+-]?[0-9]*\\.?[0-9]+)");
    private static final Pattern LONGITUDE_PATTERN = Pattern.compile("\"longitude\"\\s*:\\s*([+-]?[0-9]*\\.?[0-9]+)");
    private static final Pattern TEMPERATURE_PATTERN = Pattern.compile("\"temperature_2m\"\\s*:\\s*([+-]?[0-9]*\\.?[0-9]+)");
    private static final Pattern WINDSPEED_PATTERN = Pattern.compile("\"windspeed_10m\"\\s*:\\s*([+-]?[0-9]*\\.?[0-9]+)");
    private static final Pattern HUMIDITY_PATTERN = Pattern.compile("\"relative_humidity_2m\"\\s*:\\s*([+-]?[0-9]*\\.?[0-9]+)");
    private static final Pattern PRECIPITATION_PATTERN = Pattern.compile("\"precipitation\"\\s*:\\s*([+-]?[0-9]*\\.?[0-9]+)");
    private static final Pattern WEATHER_CODE_PATTERN = Pattern.compile("\"weather_code\"\\s*:\\s*([0-9]+)");

    /**
     * @param weatherCode Codice numerico del meteo secondo standard WMO.
     * @return Descrizione italiana del meteo (es. "Cielo sereno", "Pioggia leggera").
     */
    public static String getWeatherDescription(int weatherCode) {
        switch (weatherCode) {
            case 0: return "☀️ Cielo sereno";
            case 1: return "🌤️ Principalmente sereno";
            case 2: return "⛅ Parzialmente nuvoloso";
            case 3: return "☁️ Nuvoloso";
            case 45: return "🌫️ Nebbia";
            case 48: return "❄️ Nebbia gelida";
            case 51: return "🌧️ Pioggia leggera";
            case 53: return "🌧️ Pioggia moderata";
            case 55: return "⛈️ Pioggia intensa";
            case 61: return "🌧️ Pioggia";
            case 63: return "🌧️ Pioggia moderata";
            case 65: return "⛈️ Pioggia intensa";
            case 71: return "❄️ Neve leggera";
            case 73: return "❄️ Neve moderata";
            case 75: return "❄️ Neve intensa";
            case 77: return "❄️ Chicchi di neve";
            case 80: return "🌧️ Rovescio leggero";
            case 81: return "🌧️ Rovescio moderato";
            case 82: return "⛈️ Rovescio violento";
            case 95: return "⛈️ Temporale";
            case 96: return "⛈️ Temporale con grandine";
            case 99: return "⛈️ Temporale con grandine";
            default: return "❓ Condizioni sconosciute";
        }
    }

    /**
     * Esegue il parsing del JSON di geocoding e restituisce le coordinate.
     *
     * @param json Stringa JSON restituita da Open-Meteo Geocoding endpoint.
     * @return Optional.<WeatherApiClient.Coordinates> contenente latitudine e longitudine.
     *         Optional.empty() se il JSON è null/blank o il parsing fallisce.
     *
     * <pre>
     * String json = "{ \"results\": [ { \"latitude\": 41.8947, \"longitude\": 12.4853 } ] }";
     * Optional<WeatherApiClient.Coordinates> coords = JsonParser.parseCoordinates(json);
     * </pre>
     */
    public static Optional<WeatherApiClient.Coordinates> parseCoordinates(String json) {
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }

        Matcher lat = LATITUDE_PATTERN.matcher(json);
        Matcher lon = LONGITUDE_PATTERN.matcher(json);

        if (lat.find() && lon.find()) {
            try {
                double latitude = Double.parseDouble(lat.group(1));
                double longitude = Double.parseDouble(lon.group(1));
                return Optional.of(new WeatherApiClient.Coordinates(latitude, longitude));
            } catch (NumberFormatException ignore) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * Esegue il parsing del JSON meteo e restituisce un oggetto WheaterData.
     *
     * @param json Stringa JSON restituita da Open-Meteo Weather endpoint.
     * @return Optional.<WheaterData> contenente temperatura, windspeed e descrizione.
     *         Optional.empty() se il JSON è null/blank o il parsing fallisce.
     *
     * <pre>
     * String json = "{ \"current_weather\": { \"temperature\": 22.5, \"windspeed\": 5.2 } }";
     * Optional<WheaterData> weather = JsonParser.parseCurrentWeather(json);
     * </pre>
     */
    public static Optional<WheaterData> parseCurrentWeather(String json) {
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }

        Matcher temp = TEMPERATURE_PATTERN.matcher(json);
        Matcher wind = WINDSPEED_PATTERN.matcher(json);
        Matcher hum = HUMIDITY_PATTERN.matcher(json);
        Matcher prec = PRECIPITATION_PATTERN.matcher(json);
        Matcher code = WEATHER_CODE_PATTERN.matcher(json);

        if (temp.find() && wind.find() && hum.find() && prec.find() && code.find()) {
            try {
                double temperature = Double.parseDouble(temp.group(1));
                double windSpeed = Double.parseDouble(wind.group(1));
                double humidity = Double.parseDouble(hum.group(1));
                double precipitation = Double.parseDouble(prec.group(1));
                int weatherCode = Integer.parseInt(code.group(1));
                String description = getWeatherDescription(weatherCode);
                return Optional.of(new WheaterData(temperature, windSpeed, humidity, precipitation, description));
            } catch (NumberFormatException ignore) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

}

