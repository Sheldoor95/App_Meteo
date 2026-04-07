/**
 * Interroga il backend Java per ottenere i dati meteo.
 *
 * Il backend espone l'endpoint /api/weather e supporta diverse fonti dati.
 *
 * @param {string} cityName - Nome della città.
 * @param {string} source - Fonte dati: local, api, auto.
 * @returns {Promise<Object>} Dati meteo restituiti dal server.
 * @throws {Error} Errore dettagliato se qualcosa va male.
 */
async function getWeatherByCity(cityName, source = 'local') {
  if (!cityName || typeof cityName !== 'string') {
    throw new Error('❌ Il nome della città non è valido.');
  }

  const cleanedCityName = cityName.trim();
  if (cleanedCityName.length === 0) {
    throw new Error('❌ Il nome della città non può essere vuoto.');
  }

  const apiUrl = `/api/weather?city=${encodeURIComponent(cleanedCityName)}&source=${encodeURIComponent(source)}`;

  let response;
  try {
    response = await fetch(apiUrl);
  } catch (networkError) {
    throw new Error(
      `❌ Errore di rete: impossibile raggiungere il server. Controlla la connessione e riprova. Dettaglio: ${networkError.message}`
    );
  }

  let payload;
  try {
    payload = await response.json();
  } catch (parseError) {
    throw new Error('❌ Errore di parsing: il server ha restituito una risposta non valida.');
  }

  if (!response.ok) {
    throw new Error(payload.error || `❌ Errore server: codice ${response.status}`);
  }

  return payload;
}

export { getWeatherByCity };
