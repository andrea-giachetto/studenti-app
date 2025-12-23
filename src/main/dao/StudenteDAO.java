package main.dao;

import main.infrastructure.DatabaseConnection;
import main.infrastructure.Logger;
import main.model.Studente;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) per la gestione degli studenti nel database.
 *
 * Questa classe appartiene al LAYER DAO (Data Access Layer).
 * Si occupa ESCLUSIVAMENTE delle operazioni di persistenza dei dati.
 *
 * REGOLE FONDAMENTALI DI QUESTO LAYER:
 * 1. Contiene SOLO operazioni CRUD (Create, Read, Update, Delete)
 * 2. NON contiene logica di business
 * 3. NON contiene validazioni (delegate al Service Layer)
 * 4. NON accede direttamente al database (usa DatabaseConnection)
 * 5. Utilizza PreparedStatement per prevenire SQL Injection
 *
 * Responsabilità:
 * - Inserire nuovi studenti nel database
 * - Recuperare studenti (tutti, per ID, per ricerca)
 * - Aggiornare i dati degli studenti
 * - Eliminare studenti
 * - Verificare l'esistenza di email
 *
 * Pattern utilizzato: DAO (Data Access Object)
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class StudenteDAO {

    // ==================== DIPENDENZE ====================

    /** Connessione al database (iniettata dal layer infrastructure) */
    private final DatabaseConnection databaseConnection;

    /** Logger per tracciamento operazioni */
    private final Logger logger;

    // ==================== QUERY SQL ====================

    /** Query per inserire un nuovo studente */
    private static final String SQL_INSERISCI =
        "INSERT INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES (?, ?, ?, ?, ?)";

    /** Query per ottenere tutti gli studenti */
    private static final String SQL_GET_TUTTI =
        "SELECT id, nome, cognome, email, anno, data_registrazione FROM studenti ORDER BY cognome, nome";

    /** Query per ottenere uno studente per ID */
    private static final String SQL_GET_PER_ID =
        "SELECT id, nome, cognome, email, anno, data_registrazione FROM studenti WHERE id = ?";

    /** Query per aggiornare uno studente */
    private static final String SQL_AGGIORNA =
        "UPDATE studenti SET nome = ?, cognome = ?, email = ?, anno = ? WHERE id = ?";

    /** Query per eliminare uno studente */
    private static final String SQL_ELIMINA =
        "DELETE FROM studenti WHERE id = ?";

    /** Query per verificare se un'email esiste */
    private static final String SQL_ESISTE_EMAIL =
        "SELECT COUNT(*) FROM studenti WHERE email = ?";

    /** Query per verificare se un'email esiste escludendo un ID (per update) */
    private static final String SQL_ESISTE_EMAIL_ESCLUDENDO_ID =
        "SELECT COUNT(*) FROM studenti WHERE email = ? AND id != ?";

    /** Query per cercare studenti per nome o cognome */
    private static final String SQL_CERCA_PER_NOME =
        "SELECT id, nome, cognome, email, anno, data_registrazione FROM studenti " +
        "WHERE LOWER(nome) LIKE LOWER(?) OR LOWER(cognome) LIKE LOWER(?) ORDER BY cognome, nome";

    // ==================== COSTRUTTORE ====================

    /**
     * Costruttore che inizializza le dipendenze.
     * Utilizza Dependency Injection per ottenere DatabaseConnection.
     */
    public StudenteDAO() {
        // Ottiene le istanze singleton dai layer infrastrutturali
        this.databaseConnection = DatabaseConnection.getIstanza();
        this.logger = Logger.getIstanza();
        logger.debug("StudenteDAO inizializzato");
    }

    // ==================== OPERAZIONI CRUD ====================

    /**
     * Inserisce un nuovo studente nel database.
     *
     * NOTA: Questo metodo NON esegue validazioni.
     * Le validazioni devono essere effettuate dal Service Layer.
     *
     * @param studente Oggetto Studente da inserire (l'ID verrà generato dal DB)
     * @return ID generato per il nuovo studente
     * @throws RuntimeException se l'operazione fallisce
     */
    public int inserisci(Studente studente) {
        logger.logDatabase("INSERT studente: " + studente.getEmail());

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_INSERISCI)) {

            // Imposta i parametri della query
            stmt.setString(1, studente.getNome());
            stmt.setString(2, studente.getCognome());
            stmt.setString(3, studente.getEmail());
            stmt.setInt(4, studente.getAnno());
            stmt.setString(5, studente.getDataRegistrazione().toString());

            // Esegue l'inserimento
            int righeInserite = stmt.executeUpdate();

            if (righeInserite == 0) {
                throw new RuntimeException("Inserimento studente fallito, nessuna riga inserita");
            }

            // Recupera l'ID generato usando last_insert_rowid() di SQLite
            // (getGeneratedKeys() non è supportato dal driver SQLite JDBC)
            try (Statement stmtId = getConnection().createStatement();
                 ResultSet rs = stmtId.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    int idGenerato = rs.getInt(1);
                    studente.setId(idGenerato);
                    logger.info("Studente inserito con ID: " + idGenerato);
                    return idGenerato;
                } else {
                    throw new RuntimeException("Inserimento studente fallito, nessun ID generato");
                }
            }

        } catch (SQLException e) {
            logger.error("Errore durante l'inserimento dello studente", e);
            throw new RuntimeException("Errore database durante l'inserimento: " + e.getMessage(), e);
        }
    }

    /**
     * Recupera tutti gli studenti dal database.
     *
     * @return Lista di tutti gli studenti, ordinata per cognome e nome
     */
    public List<Studente> getTutti() {
        logger.logDatabase("SELECT tutti gli studenti");
        List<Studente> studenti = new ArrayList<>();

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_GET_TUTTI);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                studenti.add(mappaStudente(rs));
            }

            logger.debug("Recuperati " + studenti.size() + " studenti");
            return studenti;

        } catch (SQLException e) {
            logger.error("Errore durante il recupero degli studenti", e);
            throw new RuntimeException("Errore database durante il recupero: " + e.getMessage(), e);
        }
    }

    /**
     * Recupera uno studente specifico per ID.
     *
     * @param id ID dello studente da cercare
     * @return Studente trovato o null se non esiste
     */
    public Studente getPerId(int id) {
        logger.logDatabase("SELECT studente per ID: " + id);

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_GET_PER_ID)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Studente studente = mappaStudente(rs);
                    logger.debug("Studente trovato: " + studente.getEmail());
                    return studente;
                } else {
                    logger.debug("Nessuno studente trovato con ID: " + id);
                    return null;
                }
            }

        } catch (SQLException e) {
            logger.error("Errore durante il recupero dello studente con ID " + id, e);
            throw new RuntimeException("Errore database durante il recupero: " + e.getMessage(), e);
        }
    }

    /**
     * Aggiorna i dati di uno studente esistente.
     *
     * NOTA: Questo metodo NON esegue validazioni.
     * Le validazioni devono essere effettuate dal Service Layer.
     *
     * @param studente Oggetto Studente con i dati aggiornati (deve avere un ID valido)
     * @return true se l'aggiornamento ha avuto successo, false altrimenti
     */
    public boolean aggiorna(Studente studente) {
        logger.logDatabase("UPDATE studente ID: " + studente.getId());

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_AGGIORNA)) {

            stmt.setString(1, studente.getNome());
            stmt.setString(2, studente.getCognome());
            stmt.setString(3, studente.getEmail());
            stmt.setInt(4, studente.getAnno());
            stmt.setInt(5, studente.getId());

            int righeAggiornate = stmt.executeUpdate();

            if (righeAggiornate > 0) {
                logger.info("Studente aggiornato con successo, ID: " + studente.getId());
                return true;
            } else {
                logger.warning("Nessuno studente aggiornato con ID: " + studente.getId());
                return false;
            }

        } catch (SQLException e) {
            logger.error("Errore durante l'aggiornamento dello studente con ID " + studente.getId(), e);
            throw new RuntimeException("Errore database durante l'aggiornamento: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina uno studente dal database.
     *
     * @param id ID dello studente da eliminare
     * @return true se l'eliminazione ha avuto successo, false altrimenti
     */
    public boolean elimina(int id) {
        logger.logDatabase("DELETE studente ID: " + id);

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_ELIMINA)) {

            stmt.setInt(1, id);

            int righeEliminate = stmt.executeUpdate();

            if (righeEliminate > 0) {
                logger.info("Studente eliminato con successo, ID: " + id);
                return true;
            } else {
                logger.warning("Nessuno studente eliminato con ID: " + id);
                return false;
            }

        } catch (SQLException e) {
            logger.error("Errore durante l'eliminazione dello studente con ID " + id, e);
            throw new RuntimeException("Errore database durante l'eliminazione: " + e.getMessage(), e);
        }
    }

    // ==================== METODI DI RICERCA ====================

    /**
     * Verifica se un'email è già presente nel database.
     *
     * @param email Email da verificare
     * @return true se l'email esiste già, false altrimenti
     */
    public boolean esisteEmail(String email) {
        logger.logDatabase("CHECK esistenza email: " + email);

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_ESISTE_EMAIL)) {

            stmt.setString(1, email.toLowerCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    boolean esiste = rs.getInt(1) > 0;
                    logger.debug("Email " + email + " esiste: " + esiste);
                    return esiste;
                }
            }

            return false;

        } catch (SQLException e) {
            logger.error("Errore durante la verifica dell'email " + email, e);
            throw new RuntimeException("Errore database durante la verifica email: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se un'email è già presente nel database, escludendo un determinato studente.
     * Utile durante l'aggiornamento per verificare che l'email non sia usata da altri.
     *
     * @param email Email da verificare
     * @param idDaEscludere ID dello studente da escludere dalla ricerca
     * @return true se l'email esiste per un altro studente, false altrimenti
     */
    public boolean esisteEmailPerAltroStudente(String email, int idDaEscludere) {
        logger.logDatabase("CHECK esistenza email per altro studente: " + email + " (escludendo ID " + idDaEscludere + ")");

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_ESISTE_EMAIL_ESCLUDENDO_ID)) {

            stmt.setString(1, email.toLowerCase());
            stmt.setInt(2, idDaEscludere);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    boolean esiste = rs.getInt(1) > 0;
                    logger.debug("Email " + email + " usata da altro studente: " + esiste);
                    return esiste;
                }
            }

            return false;

        } catch (SQLException e) {
            logger.error("Errore durante la verifica dell'email " + email, e);
            throw new RuntimeException("Errore database durante la verifica email: " + e.getMessage(), e);
        }
    }

    /**
     * Cerca studenti per nome o cognome (ricerca parziale).
     *
     * @param nome Stringa da cercare nel nome o cognome
     * @return Lista di studenti che corrispondono alla ricerca
     */
    public List<Studente> cercaPerNome(String nome) {
        logger.logDatabase("SEARCH studenti per nome/cognome: " + nome);
        List<Studente> studenti = new ArrayList<>();

        // Prepara il pattern per la ricerca LIKE
        String pattern = "%" + nome + "%";

        try (PreparedStatement stmt = getConnection().prepareStatement(SQL_CERCA_PER_NOME)) {

            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    studenti.add(mappaStudente(rs));
                }
            }

            logger.debug("Trovati " + studenti.size() + " studenti per ricerca: " + nome);
            return studenti;

        } catch (SQLException e) {
            logger.error("Errore durante la ricerca degli studenti per nome " + nome, e);
            throw new RuntimeException("Errore database durante la ricerca: " + e.getMessage(), e);
        }
    }

    // ==================== METODI PRIVATI DI SUPPORTO ====================

    /**
     * Mappa una riga del ResultSet a un oggetto Studente.
     *
     * Questo metodo centralizza la logica di mapping per garantire
     * consistenza in tutte le operazioni di lettura.
     *
     * @param rs ResultSet posizionato sulla riga da mappare
     * @return Oggetto Studente popolato con i dati della riga
     * @throws SQLException se si verifica un errore di accesso ai dati
     */
    private Studente mappaStudente(ResultSet rs) throws SQLException {
        Studente studente = new Studente();

        studente.setId(rs.getInt("id"));
        studente.setNome(rs.getString("nome"));
        studente.setCognome(rs.getString("cognome"));
        studente.setEmail(rs.getString("email"));
        studente.setAnno(rs.getInt("anno"));

        // Converte la stringa data in LocalDate
        String dataString = rs.getString("data_registrazione");
        if (dataString != null && !dataString.isEmpty()) {
            studente.setDataRegistrazione(LocalDate.parse(dataString));
        }

        return studente;
    }

    /**
     * Ottiene la connessione al database dal layer infrastructure.
     *
     * @return Oggetto Connection attivo
     */
    private Connection getConnection() {
        return databaseConnection.getConnection();
    }
}
