package main.infrastructure;

/**
 * Servizio per l'invio di email dall'applicazione.
 *
 * Questa classe appartiene al LAYER INFRASTRUCTURE.
 * Fornisce funzionalità di invio email per notifiche agli studenti.
 *
 * NOTA IMPORTANTE:
 * Questa è un'implementazione SIMULATA per scopi didattici.
 * In un ambiente di produzione, questa classe utilizzerebbe:
 * - JavaMail API (javax.mail)
 * - Un server SMTP configurato
 * - Credenziali di autenticazione
 *
 * Attualmente l'invio viene simulato con:
 * - Output sulla console
 * - Registrazione nel log
 *
 * Responsabilità:
 * - Inviare email di benvenuto ai nuovi studenti
 * - Inviare notifiche di aggiornamento
 * - Registrare tutte le operazioni di invio
 *
 * Pattern utilizzato: Singleton
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class EmailService {

    // ==================== SINGLETON ====================

    /** Istanza singleton del servizio email */
    private static EmailService istanza;

    /** Logger per tracciamento operazioni */
    private final Logger logger;

    /** Lock per thread-safety */
    private static final Object lock = new Object();

    // ==================== CONFIGURAZIONE (simulata) ====================

    /** Indirizzo email del mittente */
    private static final String MITTENTE = "noreply@gestione-studenti.it";

    /** Nome visualizzato del mittente */
    private static final String NOME_MITTENTE = "Sistema Gestione Studenti";

    // ==================== COSTRUTTORE PRIVATO ====================

    /**
     * Costruttore privato per il pattern Singleton.
     */
    private EmailService() {
        this.logger = Logger.getIstanza();
        logger.info("EmailService inizializzato (modalità simulazione)");
    }

    /**
     * Restituisce l'istanza singleton del servizio email.
     *
     * @return Istanza singleton di EmailService
     */
    public static EmailService getIstanza() {
        if (istanza == null) {
            synchronized (lock) {
                if (istanza == null) {
                    istanza = new EmailService();
                }
            }
        }
        return istanza;
    }

    // ==================== METODI PUBBLICI ====================

    /**
     * Invia un'email generica.
     * NOTA: Implementazione simulata - stampa su console e log.
     *
     * @param destinatario Indirizzo email del destinatario
     * @param oggetto Oggetto dell'email
     * @param corpo Corpo del messaggio
     * @return true se l'invio è stato simulato con successo
     */
    public boolean invia(String destinatario, String oggetto, String corpo) {
        logger.inizioOperazione("Invio email a " + destinatario);

        // Validazione parametri
        if (destinatario == null || destinatario.isEmpty()) {
            logger.error("Tentativo di invio email con destinatario vuoto");
            return false;
        }

        if (oggetto == null || oggetto.isEmpty()) {
            oggetto = "(Nessun oggetto)";
        }

        if (corpo == null) {
            corpo = "";
        }

        // Simula l'invio dell'email
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    📧 EMAIL SIMULATA                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║ DA:      " + formattaRiga(NOME_MITTENTE + " <" + MITTENTE + ">"));
        System.out.println("║ A:       " + formattaRiga(destinatario));
        System.out.println("║ OGGETTO: " + formattaRiga(oggetto));
        System.out.println("╠══════════════════════════════════════════════════════════════╣");
        System.out.println("║ CORPO:                                                       ║");

        // Stampa il corpo dell'email riga per riga
        String[] righe = corpo.split("\n");
        for (String riga : righe) {
            System.out.println("║ " + formattaRigaCorpo(riga));
        }

        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();

        // Registra nel log
        logger.info("Email inviata (simulata) a: " + destinatario + " | Oggetto: " + oggetto);
        logger.fineOperazioneSuccesso("Invio email");

        return true;
    }

    /**
     * Invia un'email di benvenuto a un nuovo studente.
     *
     * @param nomeStudente Nome completo dello studente
     * @param emailStudente Email dello studente
     * @param anno Anno di corso
     * @return true se l'invio è stato simulato con successo
     */
    public boolean inviaEmailBenvenuto(String nomeStudente, String emailStudente, int anno) {
        String oggetto = "Benvenuto nel Sistema Gestione Studenti!";

        String corpo = String.format("""
            Ciao %s!

            La tua registrazione nel Sistema Gestione Studenti è stata completata con successo.

            Ecco i dettagli della tua iscrizione:
            - Nome: %s
            - Email: %s
            - Anno di corso: %d°

            Se hai domande o necessiti di assistenza, non esitare a contattarci.

            Cordiali saluti,
            Il Team di Gestione Studenti

            ---
            Questa è un'email automatica, si prega di non rispondere.
            """,
            nomeStudente, nomeStudente, emailStudente, anno);

        return invia(emailStudente, oggetto, corpo);
    }

    /**
     * Invia una notifica di aggiornamento dati a uno studente.
     *
     * @param nomeStudente Nome completo dello studente
     * @param emailStudente Email dello studente
     * @return true se l'invio è stato simulato con successo
     */
    public boolean inviaNotificaAggiornamento(String nomeStudente, String emailStudente) {
        String oggetto = "I tuoi dati sono stati aggiornati";

        String corpo = String.format("""
            Ciao %s,

            Ti informiamo che i tuoi dati nel Sistema Gestione Studenti sono stati aggiornati.

            Se non hai richiesto questa modifica, contatta immediatamente l'amministrazione.

            Cordiali saluti,
            Il Team di Gestione Studenti
            """,
            nomeStudente);

        return invia(emailStudente, oggetto, corpo);
    }

    /**
     * Invia una notifica di eliminazione account.
     *
     * @param nomeStudente Nome completo dello studente
     * @param emailStudente Email dello studente
     * @return true se l'invio è stato simulato con successo
     */
    public boolean inviaNotificaEliminazione(String nomeStudente, String emailStudente) {
        String oggetto = "Account rimosso dal sistema";

        String corpo = String.format("""
            Ciao %s,

            Ti informiamo che il tuo account è stato rimosso dal Sistema Gestione Studenti.

            Se ritieni che questa operazione sia stata effettuata per errore,
            contatta l'amministrazione.

            Cordiali saluti,
            Il Team di Gestione Studenti
            """,
            nomeStudente);

        return invia(emailStudente, oggetto, corpo);
    }

    // ==================== METODI PRIVATI DI UTILITÀ ====================

    /**
     * Formatta una riga per l'output dell'email simulata.
     * Tronca le righe troppo lunghe.
     *
     * @param testo Testo da formattare
     * @return Testo formattato con padding
     */
    private String formattaRiga(String testo) {
        int lunghezzaMax = 50;
        if (testo.length() > lunghezzaMax) {
            testo = testo.substring(0, lunghezzaMax - 3) + "...";
        }
        return String.format("%-50s║", testo);
    }

    /**
     * Formatta una riga del corpo dell'email.
     *
     * @param testo Testo da formattare
     * @return Testo formattato con padding
     */
    private String formattaRigaCorpo(String testo) {
        int lunghezzaMax = 60;
        if (testo.length() > lunghezzaMax) {
            testo = testo.substring(0, lunghezzaMax - 3) + "...";
        }
        return String.format("%-60s║", testo);
    }

    /**
     * Verifica se un indirizzo email ha un formato valido (controllo base).
     *
     * @param email Indirizzo email da verificare
     * @return true se l'email sembra valida
     */
    public boolean isEmailValida(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // Controllo base: deve contenere @ e un punto dopo la @
        return email.contains("@") && email.indexOf('.', email.indexOf('@')) > 0;
    }
}
