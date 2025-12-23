package main.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Classe modello che rappresenta uno Studente nel sistema.
 *
 * Questa classe appartiene al LAYER MODEL (condiviso da tutti i livelli).
 * Contiene solo dati e metodi di accesso (getters/setters), senza logica di business.
 *
 * Responsabilità:
 * - Rappresentare i dati di uno studente
 * - Fornire metodi di accesso ai campi
 * - NON contiene validazioni (delegate al Service Layer)
 * - NON contiene logica di persistenza (delegate al DAO Layer)
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class Studente {

    // ==================== CAMPI PRIVATI ====================

    /** Identificativo univoco dello studente (generato dal database) */
    private int id;

    /** Nome dello studente */
    private String nome;

    /** Cognome dello studente */
    private String cognome;

    /** Indirizzo email dello studente (deve essere univoco) */
    private String email;

    /** Anno di corso (valori validi: 1-5) */
    private int anno;

    /** Data di registrazione nel sistema */
    private LocalDate dataRegistrazione;

    // ==================== COSTRUTTORI ====================

    /**
     * Costruttore vuoto.
     * Necessario per la creazione di istanze vuote da popolare successivamente.
     */
    public Studente() {
    }

    /**
     * Costruttore completo con tutti i campi.
     * Utilizzato principalmente quando si caricano dati dal database.
     *
     * @param id Identificativo univoco
     * @param nome Nome dello studente
     * @param cognome Cognome dello studente
     * @param email Email dello studente
     * @param anno Anno di corso (1-5)
     * @param dataRegistrazione Data di registrazione
     */
    public Studente(int id, String nome, String cognome, String email, int anno, LocalDate dataRegistrazione) {
        this.id = id;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.anno = anno;
        this.dataRegistrazione = dataRegistrazione;
    }

    /**
     * Costruttore senza ID.
     * Utilizzato per la creazione di nuovi studenti (l'ID sarà generato dal database).
     *
     * @param nome Nome dello studente
     * @param cognome Cognome dello studente
     * @param email Email dello studente
     * @param anno Anno di corso (1-5)
     * @param dataRegistrazione Data di registrazione
     */
    public Studente(String nome, String cognome, String email, int anno, LocalDate dataRegistrazione) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.anno = anno;
        this.dataRegistrazione = dataRegistrazione;
    }

    // ==================== GETTERS ====================

    /**
     * Restituisce l'ID dello studente.
     * @return Identificativo univoco dello studente
     */
    public int getId() {
        return id;
    }

    /**
     * Restituisce il nome dello studente.
     * @return Nome dello studente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Restituisce il cognome dello studente.
     * @return Cognome dello studente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * Restituisce l'email dello studente.
     * @return Email dello studente
     */
    public String getEmail() {
        return email;
    }

    /**
     * Restituisce l'anno di corso dello studente.
     * @return Anno di corso (1-5)
     */
    public int getAnno() {
        return anno;
    }

    /**
     * Restituisce la data di registrazione dello studente.
     * @return Data di registrazione nel sistema
     */
    public LocalDate getDataRegistrazione() {
        return dataRegistrazione;
    }

    // ==================== SETTERS ====================

    /**
     * Imposta l'ID dello studente.
     * @param id Nuovo identificativo
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Imposta il nome dello studente.
     * @param nome Nuovo nome
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Imposta il cognome dello studente.
     * @param cognome Nuovo cognome
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * Imposta l'email dello studente.
     * @param email Nuova email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Imposta l'anno di corso dello studente.
     * @param anno Nuovo anno di corso
     */
    public void setAnno(int anno) {
        this.anno = anno;
    }

    /**
     * Imposta la data di registrazione dello studente.
     * @param dataRegistrazione Nuova data di registrazione
     */
    public void setDataRegistrazione(LocalDate dataRegistrazione) {
        this.dataRegistrazione = dataRegistrazione;
    }

    // ==================== METODI DI UTILITÀ ====================

    /**
     * Restituisce il nome completo dello studente (nome + cognome).
     * @return Nome completo formattato
     */
    public String getNomeCompleto() {
        return nome + " " + cognome;
    }

    /**
     * Restituisce la data di registrazione formattata come stringa.
     * @return Data formattata nel formato dd/MM/yyyy
     */
    public String getDataRegistrazioneFormattata() {
        if (dataRegistrazione != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return dataRegistrazione.format(formatter);
        }
        return "";
    }

    /**
     * Rappresentazione testuale dello studente.
     * Utile per debugging e logging.
     *
     * @return Stringa con tutti i dettagli dello studente
     */
    @Override
    public String toString() {
        return "Studente{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", cognome='" + cognome + '\'' +
                ", email='" + email + '\'' +
                ", anno=" + anno +
                ", dataRegistrazione=" + dataRegistrazione +
                '}';
    }

    /**
     * Verifica l'uguaglianza tra due studenti basata sull'ID.
     *
     * @param obj Oggetto da confrontare
     * @return true se gli studenti hanno lo stesso ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Studente studente = (Studente) obj;
        return id == studente.id;
    }

    /**
     * Calcola l'hash code basato sull'ID.
     * @return Hash code dello studente
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
