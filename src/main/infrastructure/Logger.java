package main.infrastructure;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe Logger per la gestione centralizzata dei log dell'applicazione.
 *
 * Questa classe appartiene al LAYER INFRASTRUCTURE.
 * Fornisce funzionalità di logging per tutte le operazioni del sistema.
 *
 * Responsabilità:
 * - Scrivere messaggi di log su file
 * - Formattare i messaggi con timestamp
 * - Gestire diversi livelli di log (INFO, ERROR, WARNING, DEBUG)
 *
 * Pattern utilizzato: Singleton
 * - Una sola istanza del logger in tutta l'applicazione
 * - Accesso thread-safe
 *
 * File di output: app.log (nella directory corrente)
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class Logger {

    // ==================== COSTANTI ====================

    /** Nome del file di log */
    private static final String LOG_FILE = "app.log";

    /** Formato del timestamp nei log */
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    // ==================== SINGLETON ====================

    /** Istanza singleton del logger */
    private static Logger istanza;

    /** Lock per thread-safety */
    private static final Object lock = new Object();

    // ==================== COSTRUTTORE PRIVATO ====================

    /**
     * Costruttore privato per il pattern Singleton.
     * Impedisce la creazione diretta di istanze.
     */
    private Logger() {
        // Costruttore privato per Singleton
        // Inizializza il file di log con un messaggio di avvio
        scriviSuFile("=".repeat(60));
        scriviSuFile("APPLICAZIONE AVVIATA - " + getTimestamp());
        scriviSuFile("=".repeat(60));
    }

    /**
     * Restituisce l'istanza singleton del Logger.
     * Utilizza double-checked locking per thread-safety.
     *
     * @return Istanza singleton del Logger
     */
    public static Logger getIstanza() {
        if (istanza == null) {
            synchronized (lock) {
                if (istanza == null) {
                    istanza = new Logger();
                }
            }
        }
        return istanza;
    }

    // ==================== METODI PUBBLICI DI LOGGING ====================

    /**
     * Registra un messaggio informativo.
     * Utilizzare per operazioni normali e di routine.
     *
     * @param messaggio Messaggio da registrare
     */
    public void info(String messaggio) {
        log("INFO", messaggio);
    }

    /**
     * Registra un messaggio di errore con l'eccezione associata.
     * Utilizzare per errori che richiedono attenzione.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param eccezione Eccezione che ha causato l'errore (può essere null)
     */
    public void error(String messaggio, Exception eccezione) {
        StringBuilder sb = new StringBuilder();
        sb.append(messaggio);

        if (eccezione != null) {
            sb.append(" | Eccezione: ").append(eccezione.getClass().getSimpleName());
            sb.append(" - ").append(eccezione.getMessage());

            // Aggiungi lo stack trace (prime 5 righe)
            StackTraceElement[] stackTrace = eccezione.getStackTrace();
            if (stackTrace.length > 0) {
                sb.append("\n    Stack trace:");
                int limite = Math.min(5, stackTrace.length);
                for (int i = 0; i < limite; i++) {
                    sb.append("\n      at ").append(stackTrace[i].toString());
                }
                if (stackTrace.length > 5) {
                    sb.append("\n      ... e altre ").append(stackTrace.length - 5).append(" righe");
                }
            }
        }

        log("ERROR", sb.toString());

        // Stampa anche su console per errori critici
        System.err.println("[ERROR] " + messaggio);
        if (eccezione != null) {
            eccezione.printStackTrace();
        }
    }

    /**
     * Registra un messaggio di errore senza eccezione.
     * Utilizzare per errori logici senza eccezione Java.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     */
    public void error(String messaggio) {
        error(messaggio, null);
    }

    /**
     * Registra un messaggio di avviso.
     * Utilizzare per situazioni anomale ma non critiche.
     *
     * @param messaggio Messaggio di avviso
     */
    public void warning(String messaggio) {
        log("WARNING", messaggio);
    }

    /**
     * Registra un messaggio di debug.
     * Utilizzare per informazioni dettagliate durante lo sviluppo.
     *
     * @param messaggio Messaggio di debug
     */
    public void debug(String messaggio) {
        log("DEBUG", messaggio);
    }

    // ==================== METODI PRIVATI ====================

    /**
     * Metodo interno per la formattazione e scrittura del log.
     *
     * @param livello Livello del log (INFO, ERROR, WARNING, DEBUG)
     * @param messaggio Messaggio da registrare
     */
    private void log(String livello, String messaggio) {
        String rigaLog = String.format("[%s] [%s] %s",
                getTimestamp(),
                livello,
                messaggio);

        scriviSuFile(rigaLog);

        // Per debug, stampa anche su console
        if ("DEBUG".equals(livello)) {
            System.out.println(rigaLog);
        }
    }

    /**
     * Restituisce il timestamp corrente formattato.
     *
     * @return Timestamp nel formato yyyy-MM-dd HH:mm:ss.SSS
     */
    private String getTimestamp() {
        return LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }

    /**
     * Scrive una riga sul file di log.
     * Utilizza append mode per aggiungere ai log esistenti.
     *
     * @param riga Riga da scrivere nel file
     */
    private void scriviSuFile(String riga) {
        // Sincronizzato per evitare problemi di concorrenza
        synchronized (lock) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
                writer.println(riga);
            } catch (IOException e) {
                // Se non riusciamo a scrivere sul file, stampiamo su console
                System.err.println("Impossibile scrivere sul file di log: " + e.getMessage());
                System.err.println("Messaggio originale: " + riga);
            }
        }
    }

    // ==================== METODI DI UTILITÀ ====================

    /**
     * Registra l'inizio di un'operazione.
     * Utile per tracciare il flusso dell'applicazione.
     *
     * @param operazione Nome dell'operazione
     */
    public void inizioOperazione(String operazione) {
        info(">>> INIZIO: " + operazione);
    }

    /**
     * Registra la fine di un'operazione con successo.
     *
     * @param operazione Nome dell'operazione
     */
    public void fineOperazioneSuccesso(String operazione) {
        info("<<< FINE (successo): " + operazione);
    }

    /**
     * Registra la fine di un'operazione con errore.
     *
     * @param operazione Nome dell'operazione
     * @param errore Descrizione dell'errore
     */
    public void fineOperazioneErrore(String operazione, String errore) {
        error("<<< FINE (errore): " + operazione + " - " + errore);
    }

    /**
     * Registra un evento di accesso al database.
     *
     * @param query Descrizione o tipo della query
     */
    public void logDatabase(String query) {
        debug("DATABASE: " + query);
    }

    /**
     * Registra un'azione dell'utente dall'interfaccia grafica.
     *
     * @param azione Descrizione dell'azione
     */
    public void logAzioneUtente(String azione) {
        info("UTENTE: " + azione);
    }
}
