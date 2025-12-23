package main.service.exception;

/**
 * Eccezione per errori di validazione dei dati.
 *
 * Questa eccezione appartiene al LAYER SERVICE (Business Logic).
 * Viene lanciata quando i dati inseriti dall'utente non rispettano
 * le regole di validazione definite nel sistema.
 *
 * È un'eccezione CHECKED (estende Exception) perché:
 * - Gli errori di validazione sono prevedibili
 * - Il chiamante DEVE gestire questi errori
 * - L'utente deve essere informato del problema
 *
 * Esempi di utilizzo:
 * - Nome troppo corto o con caratteri non validi
 * - Email con formato non valido
 * - Anno di corso fuori range (1-5)
 * - Campi obbligatori vuoti
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class ValidationException extends Exception {

    // ==================== CAMPI ====================

    /** Campo che ha causato l'errore di validazione */
    private final String campo;

    /** Valore che ha causato l'errore (può essere null) */
    private final String valoreInvalido;

    // ==================== COSTRUTTORI ====================

    /**
     * Costruttore con solo messaggio.
     * Da usare per errori di validazione generici.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     */
    public ValidationException(String messaggio) {
        super(messaggio);
        this.campo = null;
        this.valoreInvalido = null;
    }

    /**
     * Costruttore con messaggio e campo.
     * Da usare quando si conosce quale campo ha causato l'errore.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param campo Nome del campo che ha causato l'errore
     */
    public ValidationException(String messaggio, String campo) {
        super(messaggio);
        this.campo = campo;
        this.valoreInvalido = null;
    }

    /**
     * Costruttore completo con messaggio, campo e valore.
     * Da usare per fornire informazioni dettagliate sull'errore.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param campo Nome del campo che ha causato l'errore
     * @param valoreInvalido Valore che ha causato l'errore
     */
    public ValidationException(String messaggio, String campo, String valoreInvalido) {
        super(messaggio);
        this.campo = campo;
        this.valoreInvalido = valoreInvalido;
    }

    /**
     * Costruttore con messaggio e causa.
     * Da usare quando l'errore deriva da un'altra eccezione.
     *
     * @param messaggio Messaggio descrittivo dell'errore
     * @param causa Eccezione che ha causato questo errore
     */
    public ValidationException(String messaggio, Throwable causa) {
        super(messaggio, causa);
        this.campo = null;
        this.valoreInvalido = null;
    }

    // ==================== GETTERS ====================

    /**
     * Restituisce il nome del campo che ha causato l'errore.
     *
     * @return Nome del campo o null se non specificato
     */
    public String getCampo() {
        return campo;
    }

    /**
     * Restituisce il valore che ha causato l'errore.
     *
     * @return Valore invalido o null se non specificato
     */
    public String getValoreInvalido() {
        return valoreInvalido;
    }

    // ==================== METODI DI UTILITÀ ====================

    /**
     * Restituisce un messaggio formattato per l'utente.
     * Include informazioni sul campo se disponibili.
     *
     * @return Messaggio formattato per la visualizzazione
     */
    public String getMessaggioUtente() {
        StringBuilder sb = new StringBuilder();
        sb.append("Errore di validazione");

        if (campo != null) {
            sb.append(" nel campo '").append(campo).append("'");
        }

        sb.append(": ").append(getMessage());

        if (valoreInvalido != null && !valoreInvalido.isEmpty()) {
            sb.append(" (valore inserito: '").append(valoreInvalido).append("')");
        }

        return sb.toString();
    }

    /**
     * Verifica se l'eccezione è relativa a un campo specifico.
     *
     * @param nomeCampo Nome del campo da verificare
     * @return true se l'eccezione riguarda il campo specificato
     */
    public boolean riguardaCampo(String nomeCampo) {
        return campo != null && campo.equalsIgnoreCase(nomeCampo);
    }

    /**
     * Rappresentazione testuale dell'eccezione per il logging.
     *
     * @return Stringa con tutti i dettagli dell'eccezione
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ValidationException{");
        sb.append("messaggio='").append(getMessage()).append("'");

        if (campo != null) {
            sb.append(", campo='").append(campo).append("'");
        }

        if (valoreInvalido != null) {
            sb.append(", valoreInvalido='").append(valoreInvalido).append("'");
        }

        sb.append("}");
        return sb.toString();
    }
}
