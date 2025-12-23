package main.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Classe modello che rappresenta un Voto assegnato a uno Studente.
 *
 * Questa classe appartiene al LAYER MODEL (condiviso da tutti i livelli).
 * Rappresenta la valutazione di uno studente in una determinata materia.
 *
 * Responsabilità:
 * - Rappresentare i dati di un voto
 * - Fornire metodi di accesso ai campi
 * - NON contiene validazioni (delegate al Service Layer)
 * - NON contiene logica di persistenza (delegate al DAO Layer)
 *
 * Nota: Questa classe è predisposta per future estensioni del sistema.
 * Attualmente il sistema gestisce solo gli studenti, ma questa classe
 * permette di aggiungere la gestione dei voti in futuro.
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class Voto {

    // ==================== CAMPI PRIVATI ====================

    /** Identificativo univoco del voto (generato dal database) */
    private int id;

    /** ID dello studente a cui appartiene il voto */
    private int studenteId;

    /** Nome della materia */
    private String materia;

    /** Valore del voto (tipicamente da 1 a 10 o da 18 a 30) */
    private double valore;

    /** Data in cui è stato assegnato il voto */
    private LocalDate dataVoto;

    /** Note aggiuntive sul voto (opzionale) */
    private String note;

    // ==================== COSTRUTTORI ====================

    /**
     * Costruttore vuoto.
     * Necessario per la creazione di istanze vuote da popolare successivamente.
     */
    public Voto() {
    }

    /**
     * Costruttore completo con tutti i campi.
     * Utilizzato principalmente quando si caricano dati dal database.
     *
     * @param id Identificativo univoco del voto
     * @param studenteId ID dello studente associato
     * @param materia Nome della materia
     * @param valore Valore numerico del voto
     * @param dataVoto Data di assegnazione del voto
     * @param note Note aggiuntive (può essere null)
     */
    public Voto(int id, int studenteId, String materia, double valore, LocalDate dataVoto, String note) {
        this.id = id;
        this.studenteId = studenteId;
        this.materia = materia;
        this.valore = valore;
        this.dataVoto = dataVoto;
        this.note = note;
    }

    /**
     * Costruttore senza ID.
     * Utilizzato per la creazione di nuovi voti (l'ID sarà generato dal database).
     *
     * @param studenteId ID dello studente associato
     * @param materia Nome della materia
     * @param valore Valore numerico del voto
     * @param dataVoto Data di assegnazione del voto
     */
    public Voto(int studenteId, String materia, double valore, LocalDate dataVoto) {
        this.studenteId = studenteId;
        this.materia = materia;
        this.valore = valore;
        this.dataVoto = dataVoto;
    }

    // ==================== GETTERS ====================

    /**
     * Restituisce l'ID del voto.
     * @return Identificativo univoco del voto
     */
    public int getId() {
        return id;
    }

    /**
     * Restituisce l'ID dello studente associato.
     * @return ID dello studente
     */
    public int getStudenteId() {
        return studenteId;
    }

    /**
     * Restituisce il nome della materia.
     * @return Nome della materia
     */
    public String getMateria() {
        return materia;
    }

    /**
     * Restituisce il valore numerico del voto.
     * @return Valore del voto
     */
    public double getValore() {
        return valore;
    }

    /**
     * Restituisce la data di assegnazione del voto.
     * @return Data del voto
     */
    public LocalDate getDataVoto() {
        return dataVoto;
    }

    /**
     * Restituisce le note aggiuntive.
     * @return Note (può essere null o vuoto)
     */
    public String getNote() {
        return note;
    }

    // ==================== SETTERS ====================

    /**
     * Imposta l'ID del voto.
     * @param id Nuovo identificativo
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Imposta l'ID dello studente associato.
     * @param studenteId Nuovo ID studente
     */
    public void setStudenteId(int studenteId) {
        this.studenteId = studenteId;
    }

    /**
     * Imposta il nome della materia.
     * @param materia Nuovo nome materia
     */
    public void setMateria(String materia) {
        this.materia = materia;
    }

    /**
     * Imposta il valore del voto.
     * @param valore Nuovo valore
     */
    public void setValore(double valore) {
        this.valore = valore;
    }

    /**
     * Imposta la data del voto.
     * @param dataVoto Nuova data
     */
    public void setDataVoto(LocalDate dataVoto) {
        this.dataVoto = dataVoto;
    }

    /**
     * Imposta le note aggiuntive.
     * @param note Nuove note
     */
    public void setNote(String note) {
        this.note = note;
    }

    // ==================== METODI DI UTILITÀ ====================

    /**
     * Restituisce la data del voto formattata come stringa.
     * @return Data formattata nel formato dd/MM/yyyy
     */
    public String getDataVotoFormattata() {
        if (dataVoto != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return dataVoto.format(formatter);
        }
        return "";
    }

    /**
     * Verifica se il voto è sufficiente.
     * Considera sufficiente un voto >= 6 (scala 1-10) o >= 18 (scala universitaria).
     *
     * @return true se il voto è sufficiente
     */
    public boolean isSufficiente() {
        // Per voti in scala 1-10
        if (valore <= 10) {
            return valore >= 6;
        }
        // Per voti in scala universitaria (18-30)
        return valore >= 18;
    }

    /**
     * Restituisce una descrizione testuale del voto.
     * @return Descrizione del voto (es. "Insufficiente", "Sufficiente", "Buono", "Ottimo")
     */
    public String getGiudizio() {
        if (valore <= 10) {
            // Scala 1-10
            if (valore < 6) return "Insufficiente";
            if (valore < 7) return "Sufficiente";
            if (valore < 8) return "Buono";
            if (valore < 9) return "Distinto";
            return "Ottimo";
        } else {
            // Scala universitaria 18-30
            if (valore < 18) return "Insufficiente";
            if (valore < 22) return "Sufficiente";
            if (valore < 25) return "Discreto";
            if (valore < 28) return "Buono";
            return "Ottimo";
        }
    }

    /**
     * Rappresentazione testuale del voto.
     * Utile per debugging e logging.
     *
     * @return Stringa con tutti i dettagli del voto
     */
    @Override
    public String toString() {
        return "Voto{" +
                "id=" + id +
                ", studenteId=" + studenteId +
                ", materia='" + materia + '\'' +
                ", valore=" + valore +
                ", dataVoto=" + dataVoto +
                ", note='" + note + '\'' +
                '}';
    }

    /**
     * Verifica l'uguaglianza tra due voti basata sull'ID.
     *
     * @param obj Oggetto da confrontare
     * @return true se i voti hanno lo stesso ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Voto voto = (Voto) obj;
        return id == voto.id;
    }

    /**
     * Calcola l'hash code basato sull'ID.
     * @return Hash code del voto
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
