package main.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Classe per la gestione della connessione al database SQLite.
 *
 * Questa classe appartiene al LAYER INFRASTRUCTURE.
 * Implementa il pattern Singleton per garantire una singola connessione
 * condivisa in tutta l'applicazione.
 *
 * Responsabilità:
 * - Creare e mantenere la connessione al database
 * - Inizializzare lo schema del database se necessario
 * - Fornire la connessione ai layer superiori (DAO)
 * - Gestire la chiusura corretta delle risorse
 *
 * Database utilizzato: SQLite
 * - File database: studenti.db
 * - Supporto foreign keys abilitato
 *
 * Pattern utilizzato: Singleton
 * - Una sola connessione attiva
 * - Accesso thread-safe
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class DatabaseConnection {

    // ==================== COSTANTI ====================

    /** URL di connessione al database SQLite */
    private static final String DATABASE_URL = "jdbc:sqlite:studenti.db";

    // ==================== SINGLETON ====================

    /** Istanza singleton della connessione */
    private static DatabaseConnection istanza;

    /** Connessione al database */
    private Connection connessione;

    /** Logger per tracciamento operazioni */
    private final Logger logger;

    /** Lock per thread-safety */
    private static final Object lock = new Object();

    // ==================== COSTRUTTORE PRIVATO ====================

    /**
     * Costruttore privato per il pattern Singleton.
     * Inizializza la connessione e crea lo schema se necessario.
     */
    private DatabaseConnection() {
        this.logger = Logger.getIstanza();
        logger.info("Inizializzazione DatabaseConnection...");

        try {
            // Carica il driver JDBC per SQLite
            Class.forName("org.sqlite.JDBC");
            logger.info("Driver SQLite JDBC caricato correttamente");

            // Crea la connessione
            connessione = DriverManager.getConnection(DATABASE_URL);
            logger.info("Connessione al database stabilita: " + DATABASE_URL);

            // Abilita il supporto per le foreign keys
            abilitaForeignKeys();

            // Crea lo schema se non esiste
            creaSchema();

        } catch (ClassNotFoundException e) {
            logger.error("Driver SQLite JDBC non trovato. Assicurarsi che sqlite-jdbc sia nel classpath.", e);
            throw new RuntimeException("Driver SQLite JDBC non trovato", e);
        } catch (SQLException e) {
            logger.error("Errore nella connessione al database", e);
            throw new RuntimeException("Impossibile connettersi al database", e);
        }
    }

    /**
     * Restituisce l'istanza singleton di DatabaseConnection.
     * Crea l'istanza se non esiste ancora.
     *
     * @return Istanza singleton di DatabaseConnection
     */
    public static DatabaseConnection getIstanza() {
        if (istanza == null) {
            synchronized (lock) {
                if (istanza == null) {
                    istanza = new DatabaseConnection();
                }
            }
        }
        return istanza;
    }

    // ==================== METODI PUBBLICI ====================

    /**
     * Restituisce la connessione attiva al database.
     * Verifica che la connessione sia ancora valida e la ricrea se necessario.
     *
     * @return Oggetto Connection attivo
     * @throws RuntimeException se impossibile ottenere una connessione
     */
    public Connection getConnection() {
        try {
            // Verifica se la connessione è ancora valida
            if (connessione == null || connessione.isClosed()) {
                logger.warning("Connessione chiusa o nulla, tentativo di riconnessione...");
                connessione = DriverManager.getConnection(DATABASE_URL);
                abilitaForeignKeys();
                logger.info("Riconnessione al database riuscita");
            }
            return connessione;
        } catch (SQLException e) {
            logger.error("Impossibile ottenere la connessione al database", e);
            throw new RuntimeException("Errore di connessione al database", e);
        }
    }

    /**
     * Chiude la connessione al database.
     * Da chiamare alla chiusura dell'applicazione.
     */
    public void close() {
        logger.info("Chiusura connessione database...");
        try {
            if (connessione != null && !connessione.isClosed()) {
                connessione.close();
                logger.info("Connessione al database chiusa correttamente");
            }
        } catch (SQLException e) {
            logger.error("Errore durante la chiusura della connessione", e);
        }
    }

    // ==================== METODI PRIVATI ====================

    /**
     * Abilita il supporto per le foreign keys in SQLite.
     * Di default SQLite non verifica le foreign keys.
     */
    private void abilitaForeignKeys() {
        try (Statement stmt = connessione.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            logger.debug("Foreign keys abilitate");
        } catch (SQLException e) {
            logger.error("Errore nell'abilitazione delle foreign keys", e);
        }
    }

    /**
     * Crea lo schema del database se non esiste.
     * Questa operazione è idempotente (può essere eseguita più volte senza effetti).
     */
    private void creaSchema() {
        logger.info("Creazione/verifica schema database...");

        // SQL per la creazione della tabella studenti
        String sqlStudenti = """
            CREATE TABLE IF NOT EXISTS studenti (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                cognome TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                anno INTEGER NOT NULL,
                data_registrazione DATE NOT NULL
            )
            """;

        // SQL per la creazione della tabella voti (per future estensioni)
        String sqlVoti = """
            CREATE TABLE IF NOT EXISTS voti (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                studente_id INTEGER NOT NULL,
                materia TEXT NOT NULL,
                valore REAL NOT NULL,
                data_voto DATE NOT NULL,
                note TEXT,
                FOREIGN KEY (studente_id) REFERENCES studenti(id) ON DELETE CASCADE
            )
            """;

        try (Statement stmt = connessione.createStatement()) {
            // Crea tabella studenti
            stmt.execute(sqlStudenti);
            logger.info("Tabella 'studenti' verificata/creata");

            // Crea tabella voti
            stmt.execute(sqlVoti);
            logger.info("Tabella 'voti' verificata/creata");

            // Inserisci dati di esempio se la tabella è vuota
            inserisciDatiDiEsempio(stmt);

        } catch (SQLException e) {
            logger.error("Errore nella creazione dello schema", e);
            throw new RuntimeException("Impossibile creare lo schema del database", e);
        }
    }

    /**
     * Inserisce dati di esempio nel database se vuoto.
     * Questo facilita il testing dell'applicazione.
     *
     * @param stmt Statement da utilizzare per le query
     */
    private void inserisciDatiDiEsempio(Statement stmt) {
        try {
            // Controlla se ci sono già dati
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM studenti");
            if (rs.next() && rs.getInt(1) > 0) {
                logger.debug("Database già popolato, skip inserimento dati di esempio");
                return;
            }

            logger.info("Inserimento dati di esempio...");

            // Inserisci 5 studenti di esempio
            String[] inserimenti = {
                "INSERT INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES ('Mario', 'Rossi', 'mario.rossi@email.it', 1, '2024-09-01')",
                "INSERT INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES ('Giulia', 'Bianchi', 'giulia.bianchi@email.it', 2, '2024-09-02')",
                "INSERT INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES ('Luca', 'Verdi', 'luca.verdi@email.it', 3, '2024-09-03')",
                "INSERT INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES ('Sara', 'Neri', 'sara.neri@email.it', 4, '2024-09-04')",
                "INSERT INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES ('Andrea', 'Gialli', 'andrea.gialli@email.it', 5, '2024-09-05')"
            };

            for (String sql : inserimenti) {
                stmt.execute(sql);
            }

            logger.info("Inseriti " + inserimenti.length + " studenti di esempio");

        } catch (SQLException e) {
            logger.warning("Impossibile inserire dati di esempio: " + e.getMessage());
            // Non lanciamo eccezione, i dati di esempio non sono critici
        }
    }

    /**
     * Verifica se la connessione è attiva.
     *
     * @return true se la connessione è attiva e valida
     */
    public boolean isConnessioneAttiva() {
        try {
            return connessione != null && !connessione.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Restituisce informazioni sulla connessione per il logging.
     *
     * @return Stringa con informazioni sulla connessione
     */
    public String getInfoConnessione() {
        return "Database: SQLite | File: studenti.db | Connessione attiva: " + isConnessioneAttiva();
    }
}
