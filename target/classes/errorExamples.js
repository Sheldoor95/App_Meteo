/**
 * ============================================================
 * ESEMPI DI GESTIONE DEGLI ERRORI
 * ============================================================
 * 
 * Questi esempi mostrano come gestire diversi tipi di errori
 */

import { getWeatherByCity } from './getWeatherWithErrorHandling.js';

// ============================================================
// ESEMPIO 1: Input non valido (stringa vuota)
// ============================================================

async function esempio1_InputVuoto() {
    console.log('\n📍 ESEMPIO 1: Input vuoto\n');
    
    try {
        const weather = await getWeatherByCity('');
    } catch (error) {
        console.log('✓ Errore catturato correttamente:');
        console.log(error.message);
        // Output: ❌ Errore: Il nome della città non può essere vuoto
    }
}

// ============================================================
// ESEMPIO 2: Input non valido (non è una stringa)
// ============================================================

async function esempio2_InputNonStringa() {
    console.log('\n📍 ESEMPIO 2: Input non è una stringa\n');
    
    try {
        const weather = await getWeatherByCity(12345);
    } catch (error) {
        console.log('✓ Errore catturato correttamente:');
        console.log(error.message);
        // Output: ❌ Errore: Il nome della città deve essere testo
    }
}

// ============================================================
// ESEMPIO 3: Città non trovata
// ============================================================

async function esempio3_CittaNonTrovata() {
    console.log('\n📍 ESEMPIO 3: Città che non esiste\n');
    
    try {
        const weather = await getWeatherByCity('CittàInesistente123');
    } catch (error) {
        console.log('✓ Errore catturato correttamente:');
        console.log(error.message);
        // Output: ❌ Città non trovata: "CittàInesistente123" non esiste nel database.
    }
}

// ============================================================
// ESEMPIO 4: Città con spazi extra
// ============================================================

async function esempio4_CittaConSpazi() {
    console.log('\n📍 ESEMPIO 4: Città con spazi extra\n');
    
    try {
        // La funzione rimuove automaticamente gli spazi
        const weather = await getWeatherByCity('  Roma  ');
        console.log('✓ Funzionato! La città è stata trovata malgrado gli spazi.');
        console.log(weather);
    } catch (error) {
        console.log('Errore:', error.message);
    }
}

// ============================================================
// ESEMPIO 5: Successo (città valida)
// ============================================================

async function esempio5_Successo() {
    console.log('\n📍 ESEMPIO 5: Ricerca con successo\n');
    
    try {
        const weather = await getWeatherByCity('Roma');
        console.log('✓ Successo! Ecco i dati:');
        console.log(JSON.stringify(weather, null, 2));
    } catch (error) {
        console.log('❌ Errore:', error.message);
    }
}

// ============================================================
// ESEMPIO 6: Gestire gli errori con finalmente
// ============================================================

async function esempio6_FinallyBlock() {
    console.log('\n📍 ESEMPIO 6: Usare try/catch/finally\n');
    
    try {
        console.log('1. Sto cercando la città...');
        const weather = await getWeatherByCity('Milano');
        console.log('2. Città trovata!');
        console.log(weather);
    } catch (error) {
        console.log('❌ Errore:', error.message);
    } finally {
        // Questo esegue SEMPRE, sia se va bene che male
        console.log('3. Ricerca terminata');
    }
}

// ============================================================
// ESEMPIO 7: Controllare il tipo di errore
// ============================================================

async function esempio7_ControllareTipoErrore() {
    console.log('\n📍 ESEMPIO 7: Controllare il tipo di errore\n');
    
    try {
        const weather = await getWeatherByCity('CittàInesistente');
    } catch (error) {
        // Controllare se è un errore specifico
        if (error.message.includes('non trovata')) {
            console.log('👉 È un errore di città non trovata');
        } else if (error.message.includes('rete')) {
            console.log('👉 È un errore di rete');
        } else {
            console.log('👉 È un altro tipo di errore');
        }
        console.log('Messaggio:', error.message);
    }
}

// ============================================================
// ESEMPIO 8: Retry automatico
// ============================================================

async function esempio8_RetryAutomatico() {
    console.log('\n📍 ESEMPIO 8: Retry automatico\n');
    
    const maxTentavi = 3;
    let tentativo = 0;
    
    while (tentativo < maxTentavi) {
        try {
            tentativo++;
            console.log(`Tentativo ${tentativo}/${maxTentavi}...`);
            
            const weather = await getWeatherByCity('Londra');
            console.log('✓ Successo! Non serve rifare il tentativo.');
            console.log(weather);
            break; // Uscire dal loop
            
        } catch (error) {
            console.log(`❌ Tentativo ${tentativo} fallito`);
            
            if (tentativo === maxTentavi) {
                console.log(`✗ Tutti i ${maxTentavi} tentativi falliti`);
                console.log('Errore finale:', error.message);
            }
        }
    }
}

// ============================================================
// ESEGUIRE TUTTI GLI ESEMPI
// ============================================================

async function runAllExamples() {
    try {
        await esempio1_InputVuoto();
        await esempio2_InputNonStringa();
        await esempio3_CittaNonTrovata();
        await esempio4_CittaConSpazi();
        await esempio5_Successo();
        await esempio6_FinallyBlock();
        await esempio7_ControllareTipoErrore();
        await esempio8_RetryAutomatico();
    } catch (error) {
        console.error('Errore durante l\'esecuzione:', error);
    }
}

// Eseguire gli esempi
// await runAllExamples();

// Oppure eseguire uno alla volta:
// await esempio1_InputVuoto();
// await esempio3_CittaNonTrovata();
// ecc...