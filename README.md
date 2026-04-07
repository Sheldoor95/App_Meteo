# App_Meteo

## 📋 Panoramica

App_Meteo è un'applicazione Java che fornisce informazioni meteorologiche in tempo reale per qualsiasi città nel mondo. L'applicazione utilizza l'API Geocoding di Open-Meteo per convertire il nome di una città in coordinate geografiche (latitudine e longitudine), e successivamente recupera i dati meteorologici attuali tramite l'API Weather di Open-Meteo.

Il progetto ora include una interfaccia browser moderna e un backend Java che espone un semplice endpoint REST (`/api/weather`). L'interfaccia permette di scegliere la fonte dati, come il dataset locale gratuito o le chiamate all'API esterna, e popola i risultati tramite fetch verso il progetto Java.

Lo scopo del progetto è offrire un'esperienza semplice e intuitiva per ottenere informazioni meteorologiche, dimostrando come integrare API esterne in un'applicazione Java con una gestione robusta degli errori e test di integrazione.

### 🛠️ Aggiornamento refactor e nuove funzionalità

Il codice è stato recentemente refattorizzato per migliorare leggibilità, modularità e robustezza:
- `WeatherService` ora supporta fallback da dataset in-memory a chiamata API esterna.
- `WeatherApiClient` gestisce geocoding e current weather con timeout e gestione degli errori.
- `JsonParser` è stato creato con parsing minimo e validazione.
- `ConsoleUI` ora carica città dalla configurazione (`System property` / `env variable`) e gestisce eccezioni city-by-city.
- `Main` avvia un server web su `http://localhost:8080` per l'interfaccia browser, usando il CLI solo con `console`.

**Nuove funzionalità aggiunte:**
- **Dati meteo estesi**: Ora include temperatura, velocità del vento, umidità relativa e precipitazioni attuali.
- **API corrette**: Endpoint geocoding aggiornato a `geocoding-api.open-meteo.com` per evitare errori 404.
- **Fallback intelligente**: Se l'API esterna fallisce, usa dati sample locali.
- **JavaDoc completa**: Tutti i metodi chiave hanno documentazione con parametri, return e esempi.

App_Meteo è ideale sia per principianti che desiderano imparare come lavorare con API REST in Java, sia per sviluppatori che cercano un punto di partenza per progetti più complessi.

---

## ✅ Prerequisiti

Prima di iniziare, assicurati di avere installato:

- **Java Development Kit (JDK)** versione 11 o superiore
- **Maven** versione 3.6.0 o superiore
- **Connessione internet** stabile (per accedere alle API)
- **Git** (opzionale, per clonare il repository)

### Chiavi API

Per il corretto funzionamento dell'applicazione, potrebbe essere necessario configurare le seguenti variabili d'ambiente:

- `GEOCODING_API_KEY`: Chiave API per il servizio di Geocoding (facoltativa, Open-Meteo non richiede chiave per l'accesso pubblico)
- `WEATHER_API_KEY`: Chiave API per il servizio Weather (facoltativa, Open-Meteo non richiede chiave per l'accesso pubblico)
- `WEATHER_BASE_URL`: URL base per l'API weather (default: https://api.open-meteo.com)
- `GEOCODING_BASE_URL`: URL base per l'API geocoding (default: https://geocoding-api.open-meteo.com)

## 🧾 Licenze e dipendenze open source

Questo progetto utilizza solo API gratuite e librerie open source.

- Runtime Java: solo JDK standard (`java.net.http`, `com.sun.net.httpserver`, ecc.)
- API esterne: Open-Meteo (`https://open-meteo.com`) che non richiede chiave a pagamento per l'accesso pubblico
- Test: `JUnit 5`, `MockWebServer`, `Mockito`, `Jackson Databind`

Tutte le dipendenze Maven sono open source e gratuite per uso di sviluppo e test.

---

## 🚀 Istruzioni di Installazione
}
### Passo 1: Clonare il Repository

```bash
git clone <URL-del-repo>
cd App_Meteo
```

Clona il repository del progetto dalla piattaforma di hosting (GitHub, GitLab, ecc.) e accedi alla directory principale del progetto.

### Passo 2: Impostare le Variabili d'Ambiente (Opzionale)

Se intendi utilizzare chiavi API personalizzate, configura le variabili d'ambiente nel tuo sistema operativo:

**Su Linux/Mac:**

```bash
export GEOCODING_API_KEY="tua-chiave-geocoding"
export WEATHER_API_KEY="tua-chiave-weather"
```

**Su Windows (Command Prompt):**

```bash
set GEOCODING_API_KEY=tua-chiave-geocoding
set WEATHER_API_KEY=tua-chiave-weather
```

**Su Windows (PowerShell):**

```bash
$env:GEOCODING_API_KEY="tua-chiave-geocoding"
$env:WEATHER_API_KEY="tua-chiave-weather"
```

**Nota:** Open-Meteo fornisce accesso gratuito senza chiave API, quindi questo passaggio è completamente opzionale per il funzionamento base dell'applicazione.

### Passo 3: Compilare il Progetto

```bash
mvn clean install
```

Questo comando esegue le seguenti operazioni:

- Pulisce i file compilati precedentemente con `mvn clean`
- Scarica tutte le dipendenze necessarie dal repository Maven centrale
- Compila il codice sorgente
- Esegue i test automatici
- Crea il package dell'applicazione

Se tutto va bene, dovresti vedere il messaggio `BUILD SUCCESS` al termine.

### Passo 4: Eseguire i Test

```bash
mvn test
```

Questo comando esegue l'intera suite di test per verificare che l'applicazione funzioni correttamente. Assicurati che tutti i test passino prima di utilizzare l'applicazione in produzione.

---

## 📖 Guida all'Uso

### Avviare l'Applicazione

Per eseguire il server web Java e l'interfaccia browser:

```bash
mvn compile exec:java -Dexec.mainClass="com.app_meteo.Main"
```

Poi apri il browser su:

```text
http://localhost:8080
```

> Nota: l'app usa solo API gratuite di Open-Meteo e librerie Java standard. Le dipendenze Maven per il test sono open-source e non richiedono licenze commerciali a pagamento.

### Interfaccia web

L'interfaccia browser consente di:
- cercare il meteo per qualsiasi città
- scegliere la fonte dati tra dataset locale gratuito, API esterna o API esterna con fallback
- visualizzare log, risultati JSON e messaggi di errore dettagliati

### Endpoint HTTP

È disponibile anche un endpoint REST per integrazioni e fetch dal frontend:

```bash
curl "http://localhost:8080/api/weather?city=Roma&source=local"
```

Parametri supportati:
- `city`: nome della città da interrogare
- `source`: `local`, `api`, `auto`

### Flusso di Utilizzo

L'applicazione segue questo flusso semplice:

1. **Inserire una Località**: L'utente fornisce il nome di una città (es. "Roma", "Milano", "Londra")
2. **Geocoding**: L'app converte il nome della città in coordinate geografiche (latitudine e longitudine) utilizzando l'API Geocoding di Open-Meteo
3. **Richiesta Meteo**: Utilizzando le coordinate geografiche, l'app invia una richiesta all'API Weather di Open-Meteo per ottenere i dati meteorologici attuali
4. **Elaborazione Dati**: L'applicazione elabora i dati ricevuti e converte i codici meteorologici in descrizioni leggibili in italiano
5. **Visualizzazione Output**: I dati vengono presentati in un formato strutturato e leggibile con temperatura, umidità, velocità del vento e descrizione del meteo

### Eseguire Test di Integrazione

```bash
mvn test -Dtest=WeatherIntegrationTest
```

Questo comando esegue specificamente i test di integrazione, che verificano l'interazione corretta con le API esterne.

---

## 💻 Esempio di Utilizzo

### Input da Riga di Comando

```bash
$ mvn exec:java -Dexec.mainClass="com.app_meteo.Main"
🔍 Ricerca della città: "Roma"...
✓ Città trovata: Roma, Italy
  Coordinate: 41.9028, 12.4964
📡 Invio richiesta a Geocoding API...
✓ Coordinate trovate: 41.9028, 12.4964
📡 Invio richiesta a Weather API...
✓ Dati meteorologici recuperati


### Output di Esempio

```
╔══════════════════════════════════════════════════════════════╗
║                    DATI METEOROLOGICI                        ║
╠══════════════════════════════════════════════════════════════╣
║ Città:                  Roma                                  ║
║ Nazione:                Italy                                 ║
║ Coordinate:             41.9028, 12.4964                     ║
║ Fuso orario:            Europe/Rome                          ║
╠══════════════════════════════════════════════════════════════╣
║ Temperatura:            18.5°C                               ║
║ Temperatura percepita:  17.2°C                               ║
║ Umidità:                65%                                  ║
║ Velocità vento:         12.3 km/h                            ║
║ Condizioni:             ☀️ Cielo sereno                       ║
╚══════════════════════════════════════════════════════════════╝


### Log di Test di Esempio


[INFO] ✓ Test Geocoding: Città "Roma" trovata con coordinate (41.9028, 12.4964)
[INFO] ✓ Test Weather: Dati meteorologici recuperati - Temperatura: 18.5°C
[INFO] ✓ Test Descrizione Meteo: Codice 0 convertito in "☀️ Cielo sereno"
[INFO] BUILD SUCCESS - 3 tests passed


---

## 🎯 Elenco delle Funzionalità

- ✅ **Geocodifica**: Conversione precisa del nome della città in coordinate geografiche (latitudine e longitudine)
- ✅ **Recupero Meteo**: Accesso ai dati meteorologici in tempo reale tramite API Open-Meteo
- ✅ **Visualizzazione Formattata**: Output strutturato e leggibile con tabelle ASCII art
- ✅ **Gestione Errori Robusta**: Gestione completa di errori di rete, API e input non validi
- ✅ **Test di Integrazione**: Suite di test completa per garantire il corretto funzionamento
- ✅ **Descrizioni Meteo in Italiano**: Codici meteo decodificati in descrizioni comprensibili in lingua italiana
- ✅ **Informazioni Geografiche Estese**: Visualizzazione di latitudine, longitudine, fuso orario e paese
- ✅ **Validazione Input**: Controllo dei dati inseriti dall'utente prima dell'elaborazione

---

## 🔮 Miglioramenti Futuri

- 🖥️ **Interfaccia Utente Grafica (GUI)**: Creare un'interfaccia desktop intuitiva con JavaFX o Swing per un'esperienza utente migliore
- 💾 **Sistema di Cache**: Memorizzare i dati meteorologici per ridurre le richieste API e migliorare le prestazioni
- 🌍 **Provider Multipli**: Supportare provider meteorologici alternativi come OpenWeather, WeatherAPI e Weather.com
- 🌐 **Internazionalizzazione**: Supportare multiple lingue per descrizioni meteo e messaggi dell'interfaccia
- 🔄 **Retry e Backoff**: Implementare logica di retry automatico con backoff esponenziale per gestire errori transitori
- 📬 **Postman Collection**: Fornire una collezione Postman completa per testare gli endpoint API
- 📝 **File .env.example**: Aggiungere template per configurazione semplificata delle variabili d'ambiente
- 📊 **Previsioni Estese**: Includere previsioni meteorologiche a lungo termine (7 giorni, 14 giorni)
- 📱 **API REST**: Esporre un endpoint REST per integrare l'app in altri progetti web
- 🗺️ **Mappa Interattiva**: Mostrare la localizzazione della città su una mappa interattiva

---

## 📚 Note per Principianti

### Che cos'è Maven?

Maven è uno strumento di automazione per la compilazione, il test e il packaging di progetti Java. Utilizza un file `pom.xml` per gestire le dipendenze e il ciclo di vita del progetto. I comandi principali sono:

- `mvn clean`: Elimina i file compilati precedentemente e pulisce la directory target
- `mvn install`: Scarica le dipendenze dal repository centrale e compila il progetto
- `mvn test`: Esegue i test automatici per verificare il corretto funzionamento
- `mvn exec:java`: Esegue l'applicazione direttamente
- `mvn package`: Crea un JAR eseguibile del progetto

Maven semplifica la gestione delle dipendenze, evitando di scaricare manualmente ogni libreria necessaria.

### Cosa sono le Chiavi API?

Le chiavi API sono credenziali che consentono l'accesso ai servizi online in modo controllato e tracciato. Per questo progetto, Open-Meteo fornisce accesso gratuito senza richiedere una chiave di autenticazione, il che lo rende ideale per imparare senza complicazioni di registrazione. Tuttavia, �� buona pratica imparare a gestire variabili d'ambiente per la sicurezza, in modo da non esporre dati sensibili nel codice sorgente.

### Risoluzione Problemi Comuni

#### Errore: "Città non trovata"

- Verifica l'ortografia del nome della città
- Assicurati di usare il nome in inglese se il nome locale non funziona
- Prova con città più grandi e famose come Roma, Milano, Londra

#### Errore: "Connessione rifiutata" o "No internet connection"

- Controlla la tua connessione internet e assicurati di essere connesso
- Verifica che i server di Open-Meteo siano raggiungibili (puoi visitare openmeteo.com nel browser)
- Se sei dietro un firewall aziendale, potrebbe bloccare le connessioni HTTP esterne

#### Errore: "Maven not found" o "mvn: command not found"

- Assicurati che Maven sia installato nel tuo sistema
- Verifica che Maven sia aggiunto al PATH delle variabili d'ambiente del sistema
- Esegui `mvn -version` in un nuovo terminale per verificare l'installazione corretta
- Su Windows, potrebbe essere necessario riavviare il terminale o il computer dopo l'installazione

#### Errore: "Java version not compatible" o "Unsupported class version"

- Verifica che JDK 11 o superiore sia installato
- Esegui `java -version` per controllare la versione attuale
- Se hai una versione più vecchia, scarica e installa una versione più recente da oracle.com
- Su Linux, puoi usare il package manager: `sudo apt-get install default-jdk` (Debian/Ubuntu)

#### Errore: "BUILD FAILURE" durante mvn install

- Controlla che tutti i prerequisiti siano installati correttamente
- Prova a eseguire `mvn clean` prima di `mvn install`
- Verifica che il file `pom.xml` non sia corrotto o modificato
- Assicurati di avere spazio sufficiente sul disco per scaricare le dipendenze

#### Errore: "Certificate validation failed"

- Questo di solito accade dietro un proxy aziendale
- Configura Maven per usare il tuo proxy in `~/.m2/settings.xml`
- Contatta l'amministratore IT della tua azienda per le impostazioni proxy

---

## 📄 Licenza

Questo progetto è distribuito sotto la licenza **MIT**. Sei libero di usarlo, modificarlo e distribuirlo secondo i termini della licenza. La licenza MIT è permissiva e permette l'uso commerciale, modifiche e distribuzioni con poche restrizioni.

---

## 👤 Contatti

**Autore**: Gian Marco Fantini

Per domande, suggerimenti o segnalazioni di bug, puoi aprire un issue nel repository o contattare direttamente l'autore attraverso i canali disponibili nel progetto.

---

**Ultima modifica**: 2026-04-07

---

Grazie per l'utilizzo di App_Meteo! 🌤️
