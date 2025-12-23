package main.service;

import main.dao.StudenteDAO;
import main.infrastructure.EmailService;
import main.infrastructure.Logger;
import main.model.Studente;
import main.service.exception.BusinessException;
import main.service.exception.ValidationException;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service Layer per la gestione della logica di business degli studenti.
 *
 * Questa classe appartiene al LAYER SERVICE (Business Logic Layer).
 * È il cuore dell'applicazione e contiene TUTTA la logica di business.
 *
 * REGOLE FONDAMENTALI DI QUESTO LAYER:
 * 1. Contiene TUTTE le validazioni dei dati
 * 2. Contiene TUTTE le regole di business
 * 3. NON contiene query SQL (delegate al DAO Layer)
 * 4. NON contiene componenti GUI (il layer Presentation lo usa)
 * 5. È completamente testabile senza GUI
 *
 * Responsabilità:
 * - Validare i dati in input
 * - Applicare le regole di business
 * - Coordinare le operazioni tra i layer
 * - Gestire le transazioni logiche
 * - Inviare notifiche (email)
 *
 * Flusso delle chiamate:
 * GUI (Presentation) → StudenteService (Business) → StudenteDAO (Data) → Database (Infrastructure)
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class StudenteService {

    // ==================== COSTANTI DI VALIDAZIONE ====================

    /** Lunghezza minima per nome e cognome */
    private static final int LUNGHEZZA_MINIMA_NOME = 2;

    /** Lunghezza massima per nome e cognome */
    private static final int LUNGHEZZA_MASSIMA_NOME = 50;

    /** Anno minimo di corso */
    private static final int ANNO_MINIMO = 1;

    /** Anno massimo di corso */
    private static final int ANNO_MASSIMO = 5;

    /**
     * Pattern regex per validare il formato email.
     * Accetta formati standard come: nome@dominio.estensione
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    /**
     * Pattern regex per validare nomi (solo lettere, spazi e caratteri accentati).
     */
    private static final Pattern NOME_PATTERN = Pattern.compile(
        "^[a-zA-ZàèìòùÀÈÌÒÙáéíóúÁÉÍÓÚäëïöüÄËÏÖÜ\\s'-]+$"
    );

    // ==================== DIPENDENZE ====================

    /** DAO per accesso ai dati (layer sottostante) */
    private final StudenteDAO studenteDAO;

    /** Servizio email per notifiche (layer infrastructure) */
    private final EmailService emailService;

    /** Logger per tracciamento operazioni */
    private final Logger logger;

    // ==================== COSTRUTTORE ====================

    /**
     * Costruttore che inizializza le dipendenze.
     * Utilizza Dependency Injection per ottenere i servizi necessari.
     */
    public StudenteService() {
        this.studenteDAO = new StudenteDAO();
        this.emailService = EmailService.getIstanza();
        this.logger = Logger.getIstanza();
        logger.info("StudenteService inizializzato");
    }

    // ==================== METODI PUBBLICI (API DEL SERVICE) ====================

    /**
     * Crea un nuovo studente nel sistema.
     *
     * Questo metodo:
     * 1. Valida tutti i dati in input
     * 2. Applica le trasformazioni di business (capitalizzazione, normalizzazione)
     * 3. Verifica che l'email non sia già registrata
     * 4. Inserisce lo studente nel database
     * 5. Invia email di benvenuto
     *
     * @param nome Nome dello studente
     * @param cognome Cognome dello studente
     * @param email Email dello studente
     * @param anno Anno di corso (1-5)
     * @return Studente creato con ID assegnato
     * @throws ValidationException se i dati non sono validi
     * @throws BusinessException se l'email è già registrata
     */
    public Studente creaStudente(String nome, String cognome, String email, int anno)
            throws ValidationException, BusinessException {

        logger.inizioOperazione("Creazione studente: " + email);

        try {
            // ========== FASE 1: VALIDAZIONE ==========
            validaNome(nome, "nome");
            validaNome(cognome, "cognome");
            validaEmail(email);
            validaAnno(anno);

            // ========== FASE 2: TRASFORMAZIONI DI BUSINESS ==========
            // Regola: Prima lettera maiuscola per nome e cognome
            String nomeNormalizzato = capitalizza(nome.trim());
            String cognomeNormalizzato = capitalizza(cognome.trim());

            // Regola: Email sempre in minuscolo
            String emailNormalizzata = email.trim().toLowerCase();

            // ========== FASE 3: VERIFICA BUSINESS RULES ==========
            // Regola: Email deve essere univoca nel sistema
            if (studenteDAO.esisteEmail(emailNormalizzata)) {
                logger.warning("Tentativo di registrazione con email duplicata: " + emailNormalizzata);
                throw BusinessException.emailDuplicata(emailNormalizzata);
            }

            // ========== FASE 4: CREAZIONE OGGETTO STUDENTE ==========
            Studente studente = new Studente();
            studente.setNome(nomeNormalizzato);
            studente.setCognome(cognomeNormalizzato);
            studente.setEmail(emailNormalizzata);
            studente.setAnno(anno);

            // Regola: La data di registrazione è sempre la data corrente
            studente.setDataRegistrazione(LocalDate.now());

            // ========== FASE 5: PERSISTENZA (delega al DAO) ==========
            int idGenerato = studenteDAO.inserisci(studente);
            studente.setId(idGenerato);

            // ========== FASE 6: NOTIFICHE ==========
            // Regola: Inviare email di benvenuto dopo registrazione
            emailService.inviaEmailBenvenuto(
                studente.getNomeCompleto(),
                studente.getEmail(),
                studente.getAnno()
            );

            logger.fineOperazioneSuccesso("Creazione studente ID: " + idGenerato);
            return studente;

        } catch (ValidationException | BusinessException e) {
            logger.fineOperazioneErrore("Creazione studente", e.getMessage());
            throw e; // Rilancia le eccezioni di validazione/business
        } catch (Exception e) {
            logger.error("Errore imprevisto durante la creazione dello studente", e);
            throw new BusinessException("Errore durante la creazione dello studente: " + e.getMessage(), e);
        }
    }

    /**
     * Aggiorna i dati di uno studente esistente.
     *
     * Questo metodo:
     * 1. Verifica che lo studente esista
     * 2. Valida i nuovi dati
     * 3. Verifica che l'email (se cambiata) non sia già usata da altri
     * 4. Aggiorna i dati nel database
     *
     * @param studente Oggetto Studente con i dati aggiornati
     * @return Studente aggiornato
     * @throws ValidationException se i dati non sono validi
     * @throws BusinessException se lo studente non esiste o email duplicata
     */
    public Studente aggiornaStudente(Studente studente)
            throws ValidationException, BusinessException {

        logger.inizioOperazione("Aggiornamento studente ID: " + studente.getId());

        try {
            // ========== FASE 1: VERIFICA ESISTENZA ==========
            if (studente.getId() <= 0) {
                throw new ValidationException("ID studente non valido", "id");
            }

            Studente studenteEsistente = studenteDAO.getPerId(studente.getId());
            if (studenteEsistente == null) {
                throw BusinessException.studenteNonTrovato(studente.getId());
            }

            // ========== FASE 2: VALIDAZIONE ==========
            validaNome(studente.getNome(), "nome");
            validaNome(studente.getCognome(), "cognome");
            validaEmail(studente.getEmail());
            validaAnno(studente.getAnno());

            // ========== FASE 3: TRASFORMAZIONI DI BUSINESS ==========
            String nomeNormalizzato = capitalizza(studente.getNome().trim());
            String cognomeNormalizzato = capitalizza(studente.getCognome().trim());
            String emailNormalizzata = studente.getEmail().trim().toLowerCase();

            // ========== FASE 4: VERIFICA EMAIL UNIVOCA ==========
            // Regola: L'email può essere la stessa dello studente, ma non di altri
            if (studenteDAO.esisteEmailPerAltroStudente(emailNormalizzata, studente.getId())) {
                logger.warning("Tentativo di aggiornamento con email già usata: " + emailNormalizzata);
                throw BusinessException.emailDuplicata(emailNormalizzata);
            }

            // ========== FASE 5: APPLICAZIONE MODIFICHE ==========
            studente.setNome(nomeNormalizzato);
            studente.setCognome(cognomeNormalizzato);
            studente.setEmail(emailNormalizzata);
            // Mantiene la data di registrazione originale
            studente.setDataRegistrazione(studenteEsistente.getDataRegistrazione());

            // ========== FASE 6: PERSISTENZA (delega al DAO) ==========
            boolean aggiornato = studenteDAO.aggiorna(studente);

            if (!aggiornato) {
                throw new BusinessException("Impossibile aggiornare lo studente");
            }

            logger.fineOperazioneSuccesso("Aggiornamento studente ID: " + studente.getId());
            return studente;

        } catch (ValidationException | BusinessException e) {
            logger.fineOperazioneErrore("Aggiornamento studente", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Errore imprevisto durante l'aggiornamento dello studente", e);
            throw new BusinessException("Errore durante l'aggiornamento: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina uno studente dal sistema.
     *
     * @param id ID dello studente da eliminare
     * @throws BusinessException se lo studente non esiste o non può essere eliminato
     */
    public void eliminaStudente(int id) throws BusinessException {
        logger.inizioOperazione("Eliminazione studente ID: " + id);

        try {
            // ========== FASE 1: VERIFICA ESISTENZA ==========
            Studente studente = studenteDAO.getPerId(id);
            if (studente == null) {
                throw BusinessException.studenteNonTrovato(id);
            }

            // ========== FASE 2: ELIMINAZIONE (delega al DAO) ==========
            boolean eliminato = studenteDAO.elimina(id);

            if (!eliminato) {
                throw new BusinessException("Impossibile eliminare lo studente con ID " + id);
            }

            logger.fineOperazioneSuccesso("Eliminazione studente ID: " + id);

        } catch (BusinessException e) {
            logger.fineOperazioneErrore("Eliminazione studente", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Errore imprevisto durante l'eliminazione dello studente", e);
            throw new BusinessException("Errore durante l'eliminazione: " + e.getMessage(), e);
        }
    }

    /**
     * Recupera tutti gli studenti dal sistema.
     *
     * @return Lista di tutti gli studenti
     */
    public List<Studente> getTuttiStudenti() {
        logger.debug("Recupero lista completa studenti");
        return studenteDAO.getTutti();
    }

    /**
     * Cerca studenti per nome o cognome.
     *
     * @param testoRicerca Testo da cercare nel nome o cognome
     * @return Lista di studenti che corrispondono alla ricerca
     */
    public List<Studente> cercaStudentiPerNome(String testoRicerca) {
        logger.debug("Ricerca studenti per: " + testoRicerca);

        // Se il testo di ricerca è vuoto, restituisce tutti gli studenti
        if (testoRicerca == null || testoRicerca.trim().isEmpty()) {
            return getTuttiStudenti();
        }

        return studenteDAO.cercaPerNome(testoRicerca.trim());
    }

    /**
     * Recupera uno studente specifico per ID.
     *
     * @param id ID dello studente
     * @return Studente trovato o null se non esiste
     */
    public Studente getStudentePerId(int id) {
        logger.debug("Recupero studente per ID: " + id);
        return studenteDAO.getPerId(id);
    }

    // ==================== METODI PRIVATI DI VALIDAZIONE ====================

    /**
     * Valida un nome o cognome.
     *
     * Regole di validazione:
     * - Non può essere vuoto o null
     * - Lunghezza minima: 2 caratteri
     * - Lunghezza massima: 50 caratteri
     * - Può contenere solo lettere, spazi, apostrofi e trattini
     *
     * @param valore Valore da validare
     * @param nomeCampo Nome del campo per i messaggi di errore
     * @throws ValidationException se la validazione fallisce
     */
    private void validaNome(String valore, String nomeCampo) throws ValidationException {
        // Controllo null o vuoto
        if (valore == null || valore.trim().isEmpty()) {
            throw new ValidationException(
                "Il campo " + nomeCampo + " è obbligatorio",
                nomeCampo
            );
        }

        String valoreTrimmed = valore.trim();

        // Controllo lunghezza minima
        if (valoreTrimmed.length() < LUNGHEZZA_MINIMA_NOME) {
            throw new ValidationException(
                "Il " + nomeCampo + " deve contenere almeno " + LUNGHEZZA_MINIMA_NOME + " caratteri",
                nomeCampo,
                valoreTrimmed
            );
        }

        // Controllo lunghezza massima
        if (valoreTrimmed.length() > LUNGHEZZA_MASSIMA_NOME) {
            throw new ValidationException(
                "Il " + nomeCampo + " non può superare " + LUNGHEZZA_MASSIMA_NOME + " caratteri",
                nomeCampo,
                valoreTrimmed
            );
        }

        // Controllo caratteri validi (solo lettere, spazi, apostrofi, trattini)
        if (!NOME_PATTERN.matcher(valoreTrimmed).matches()) {
            throw new ValidationException(
                "Il " + nomeCampo + " può contenere solo lettere",
                nomeCampo,
                valoreTrimmed
            );
        }
    }

    /**
     * Valida un indirizzo email.
     *
     * Regole di validazione:
     * - Non può essere vuoto o null
     * - Deve avere un formato email valido
     *
     * @param email Email da validare
     * @throws ValidationException se la validazione fallisce
     */
    private void validaEmail(String email) throws ValidationException {
        // Controllo null o vuoto
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException(
                "L'email è obbligatoria",
                "email"
            );
        }

        String emailTrimmed = email.trim();

        // Controllo formato con regex
        if (!EMAIL_PATTERN.matcher(emailTrimmed).matches()) {
            throw new ValidationException(
                "Il formato dell'email non è valido",
                "email",
                emailTrimmed
            );
        }
    }

    /**
     * Valida l'anno di corso.
     *
     * Regole di validazione:
     * - Deve essere compreso tra 1 e 5
     *
     * @param anno Anno da validare
     * @throws ValidationException se la validazione fallisce
     */
    private void validaAnno(int anno) throws ValidationException {
        if (anno < ANNO_MINIMO || anno > ANNO_MASSIMO) {
            throw new ValidationException(
                "L'anno di corso deve essere compreso tra " + ANNO_MINIMO + " e " + ANNO_MASSIMO,
                "anno",
                String.valueOf(anno)
            );
        }
    }

    // ==================== METODI PRIVATI DI UTILITÀ ====================

    /**
     * Capitalizza una stringa (prima lettera maiuscola, resto minuscolo).
     *
     * Gestisce anche nomi composti con spazi, apostrofi o trattini.
     * Es: "mario" → "Mario", "de rossi" → "De Rossi", "d'alessandro" → "D'Alessandro"
     *
     * @param testo Testo da capitalizzare
     * @return Testo con le iniziali maiuscole
     */
    private String capitalizza(String testo) {
        if (testo == null || testo.isEmpty()) {
            return testo;
        }

        StringBuilder risultato = new StringBuilder();
        boolean prossimoMaiuscolo = true;

        for (char c : testo.toCharArray()) {
            if (Character.isWhitespace(c) || c == '\'' || c == '-') {
                risultato.append(c);
                prossimoMaiuscolo = true;
            } else if (prossimoMaiuscolo) {
                risultato.append(Character.toUpperCase(c));
                prossimoMaiuscolo = false;
            } else {
                risultato.append(Character.toLowerCase(c));
            }
        }

        return risultato.toString();
    }
}
