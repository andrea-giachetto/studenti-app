package main.service.exception;

/**
 * Eccezione per violazioni delle regole di business.
 *
 * Questa eccezione appartiene al LAYER SERVICE (Business Logic).
 * Viene lanciata quando un'operazione viola le regole di business
 * dell'applicazione, anche se i dati sono tecnicamente validi.
 *
 * È un'eccezione CHECKED (estende Exception) perché:
 * - Le violazioni di business sono situazioni prevedibili
 * - Il chiamante DEVE gestire questi errori
 * - L'utente deve essere informato del problema
 *
 * Differenza da ValidationException:
 * - ValidationException: dati con formato non valido (es. email senza @)
 * - BusinessException: regole di business violate (es. email già esistente)
 *
 * Esempi di utilizzo:
 * - Tentativo di registrare uno studente con email già esistente
 * - Tentativo di eliminare uno studente con voti associati
 * - Operazioni non permesse in base allo stato corrente
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class BusinessException extends Exception {

    // ==================== CAMPI ====================

    /** Codice identificativo dell'errore di business */
    private final String codiceErrore;

    /** Entità coinvolta nell'errore (es. "Studente", "Voto") */
    private final String entita;

    /** Operazione che ha causato l'errore (es. "inserimento", "eliminazione") */
    private final String operazione;

    // ==================== CODICI ERRORE PREDEFINITI ====================

    /** Email già presente nel sistema */
    public static final String ERRORE_EMAIL_DUPLICATA = "BUS001";

    /** Studente non trovato nel database */
    public static final String ERRORE_STUDENTE_NON_TROVATO = "BUS002";

    /** Impossibile eliminare studente con voti associati */
    public static final String ERRORE_STUDENTE_CON_VOTI = "BUS003";

    /** Operazione non permessa */
    public static final String ERRORE_OPERAZIONE_NON_PERMESSA = "BUS004";

    /** Errore generico di business */
    public static final String ERRORE_GENERICO = "BUS999";

    // ==================== COSTRUTTORI ====================

    /**
     * Costruttore con solo messaggio.
     * Da usare per errori di business generici.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     */
    public BusinessException(String messaggio) {
        super(messaggio);
        this.codiceErrore = ERRORE_GENERICO;
        this.entita = null;
        this.operazione = null;
    }

    /**
     * Costruttore con messaggio e codice errore.
     * Da usare per errori di business con codice specifico.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param codiceErrore Codice identificativo dell'errore
     */
    public BusinessException(String messaggio, String codiceErrore) {
        super(messaggio);
        this.codiceErrore = codiceErrore;
        this.entita = null;
        this.operazione = null;
    }

    /**
     * Costruttore completo.
     * Da usare per fornire informazioni dettagliate sull'errore.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param codiceErrore Codice identificativo dell'errore
     * @param entita Nome dell'entità coinvolta
     * @param operazione Nome dell'operazione che ha causato l'errore
     */
    public BusinessException(String messaggio, String codiceErrore, String entita, String operazione) {
        super(messaggio);
        this.codiceErrore = codiceErrore;
        this.entita = entita;
        this.operazione = operazione;
    }

    /**
     * Costruttore con messaggio e causa.
     * Da usare quando l'errore deriva da un'altra eccezione.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param causa Eccezione che ha causato questo errore
     */
    public BusinessException(String messaggio, Throwable causa) {
        super(messaggio, causa);
        this.codiceErrore = ERRORE_GENERICO;
        this.entita = null;
        this.operazione = null;
    }

    /**
     * Costruttore con messaggio, codice e causa.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param codiceErrore Codice identificativo dell'errore
     * @param causa Eccezione che ha causato questo errore
     */
    public BusinessException(String messaggio, String codiceErrore, Throwable causa) {
        super(messaggio, causa);
        this.codiceErrore = codiceErrore;
        this.entita = null;
        this.operazione = null;
    }

    // ==================== GETTERS ====================

    /**
     * Restituisce il codice dell'errore.
     *
     * @return Codice errore
     */
    public String getCodiceErrore() {
        return codiceErrore;
    }

    /**
     * Restituisce il nome dell'entità coinvolta.
     *
     * @return Nome entità o null se non specificato
     */
    public String getEntita() {
        return entita;
    }

    /**
     * Restituisce il nome dell'operazione che ha causato l'errore.
     *
     * @return Nome operazione o null se non specificato
     */
    public String getOperazione() {
        return operazione;
    }

    // ==================== METODI DI UTILITÀ ====================

    /**
     * Restituisce un messaggio formattato per l'utente.
     * Include il codice errore per riferimento al supporto.
     *
     * @return Messaggio formattato per la visualizzazione
     */
    public String getMessaggioUtente() {
        StringBuilder sb = new StringBuilder();
        sb.append(getMessage());
        sb.append(" [Codice: ").append(codiceErrore).append("]");
        return sb.toString();
    }

    /**
     * Restituisce un messaggio dettagliato per il logging.
     *
     * @return Messaggio dettagliato con tutte le informazioni
     */
    public String getMessaggioDettagliato() {
        StringBuilder sb = new StringBuilder();
        sb.append("Errore di business");

        if (entita != null) {
            sb.append(" su '").append(entita).append("'");
        }

        if (operazione != null) {
            sb.append(" durante '").append(operazione).append("'");
        }

        sb.append(": ").append(getMessage());
        sb.append(" [").append(codiceErrore).append("]");

        return sb.toString();
    }

    /**
     * Verifica se l'errore ha un codice specifico.
     *
     * @param codice Codice da verificare
     * @return true se il codice corrisponde
     */
    public boolean haCodice(String codice) {
        return codiceErrore != null && codiceErrore.equals(codice);
    }

    /**
     * Verifica se l'errore riguarda un'entità specifica.
     *
     * @param nomeEntita Nome dell'entità da verificare
     * @return true se l'errore riguarda l'entità specificata
     */
    public boolean riguardaEntita(String nomeEntita) {
        return entita != null && entita.equalsIgnoreCase(nomeEntita);
    }

    /**
     * Rappresentazione testuale dell'eccezione per il logging.
     *
     * @return Stringa con tutti i dettagli dell'eccezione
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("BusinessException{");
        sb.append("codiceErrore='").append(codiceErrore).append("'");
        sb.append(", messaggio='").append(getMessage()).append("'");

        if (entita != null) {
            sb.append(", entita='").append(entita).append("'");
        }

        if (operazione != null) {
            sb.append(", operazione='").append(operazione).append("'");
        }

        sb.append("}");
        return sb.toString();
    }

    // ==================== FACTORY METHODS ====================

    /**
     * Crea un'eccezione per email duplicata.
     *
     * @param email Email che è già presente
     * @return Nuova istanza di BusinessException
     */
    public static BusinessException emailDuplicata(String email) {
        return new BusinessException(
            "L'email '" + email + "' è già registrata nel sistema",
            ERRORE_EMAIL_DUPLICATA,
            "Studente",
            "inserimento"
        );
    }

    /**
     * Crea un'eccezione per studente non trovato.
     *
     * @param id ID dello studente non trovato
     * @return Nuova istanza di BusinessException
     */
    public static BusinessException studenteNonTrovato(int id) {
        return new BusinessException(
            "Nessuno studente trovato con ID " + id,
            ERRORE_STUDENTE_NON_TROVATO,
            "Studente",
            "ricerca"
        );
    }

    /**
     * Crea un'eccezione per tentativo di eliminazione con voti associati.
     *
     * @param id ID dello studente
     * @return Nuova istanza di BusinessException
     */
    public static BusinessException studenteConVoti(int id) {
        return new BusinessException(
            "Impossibile eliminare lo studente con ID " + id + " perché ha voti associati",
            ERRORE_STUDENTE_CON_VOTI,
            "Studente",
            "eliminazione"
        );
    }
}
