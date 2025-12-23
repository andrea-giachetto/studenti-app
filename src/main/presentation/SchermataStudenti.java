package main.presentation;

import main.infrastructure.Logger;
import main.model.Studente;
import main.presentation.components.TabellaStudenti;
import main.service.StudenteService;
import main.service.exception.BusinessException;
import main.service.exception.ValidationException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

/**
 * Schermata principale per la gestione degli studenti.
 *
 * Questa classe appartiene al LAYER PRESENTATION.
 * È responsabile dell'interfaccia utente per le operazioni CRUD sugli studenti.
 *
 * REGOLE FONDAMENTALI DI QUESTO LAYER:
 * 1. Si occupa SOLO di visualizzazione e raccolta input utente
 * 2. NON contiene logica di business (delegata a StudenteService)
 * 3. NON accede direttamente al database
 * 4. Gestisce eventi e delega operazioni al Service Layer
 * 5. Mostra messaggi di errore/successo all'utente
 *
 * Componenti:
 * - Form per inserimento/modifica dati studente
 * - Tabella per visualizzazione studenti
 * - Campo ricerca con filtro real-time
 * - Pulsanti per operazioni CRUD
 *
 * Flusso delle operazioni:
 * 1. Utente compila form o seleziona dalla tabella
 * 2. Utente clicca su un pulsante (Salva, Aggiorna, Elimina)
 * 3. SchermataStudenti raccoglie i dati e chiama StudenteService
 * 4. StudenteService esegue validazioni e logica di business
 * 5. SchermataStudenti mostra il risultato all'utente
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class SchermataStudenti extends JPanel {

    // ==================== SERVIZI (Layer inferiore) ====================

    /**
     * Service per la logica di business.
     * IMPORTANTE: È l'UNICO punto di accesso ai dati per questa classe.
     */
    private final StudenteService studenteService;

    /** Logger per tracciamento */
    private final Logger logger;

    // ==================== COMPONENTI FORM ====================

    /** Campo testo per il nome */
    private JTextField campoNome;

    /** Campo testo per il cognome */
    private JTextField campoCognome;

    /** Campo testo per l'email */
    private JTextField campoEmail;

    /** Spinner per l'anno di corso */
    private JSpinner spinnerAnno;

    /** Campo nascosto per l'ID (usato per aggiornamenti) */
    private int idStudenteCorrente = -1;

    // ==================== COMPONENTI TABELLA E RICERCA ====================

    /** Tabella personalizzata per visualizzare gli studenti */
    private TabellaStudenti tabellaStudenti;

    /** Campo per la ricerca real-time */
    private JTextField campoRicerca;

    // ==================== PULSANTI ====================

    private JButton btnSalva;
    private JButton btnAggiorna;
    private JButton btnElimina;
    private JButton btnPulisci;

    // ==================== COSTRUTTORE ====================

    /**
     * Costruttore che inizializza la schermata.
     */
    public SchermataStudenti() {
        // Inizializza il service (layer inferiore)
        this.studenteService = new StudenteService();
        this.logger = Logger.getIstanza();

        // Configura il layout
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // Costruisce l'interfaccia
        costruisciInterfaccia();

        // Carica i dati iniziali
        caricaDati();

        logger.info("SchermataStudenti inizializzata");
    }

    // ==================== COSTRUZIONE INTERFACCIA ====================

    /**
     * Costruisce tutti i componenti dell'interfaccia.
     */
    private void costruisciInterfaccia() {
        // Panel superiore con form
        add(creaPanelForm(), BorderLayout.NORTH);

        // Panel centrale con tabella
        add(creaPanelTabella(), BorderLayout.CENTER);
    }

    /**
     * Crea il pannello del form per l'inserimento dati.
     */
    private JPanel creaPanelForm() {
        JPanel panelForm = new JPanel(new BorderLayout(10, 10));
        panelForm.setBorder(new TitledBorder("Dati Studente"));

        // Panel con i campi del form
        JPanel panelCampi = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Riga 1: Nome
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panelCampi.add(new JLabel("Nome:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        campoNome = new JTextField(20);
        panelCampi.add(campoNome, gbc);

        // Riga 1: Cognome
        gbc.gridx = 2;
        gbc.weightx = 0;
        panelCampi.add(new JLabel("Cognome:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;
        campoCognome = new JTextField(20);
        panelCampi.add(campoCognome, gbc);

        // Riga 2: Email
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panelCampi.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        campoEmail = new JTextField(30);
        panelCampi.add(campoEmail, gbc);

        // Riga 2: Anno
        gbc.gridx = 2;
        gbc.weightx = 0;
        panelCampi.add(new JLabel("Anno:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.3;
        SpinnerModel spinnerModel = new SpinnerNumberModel(1, 1, 5, 1);
        spinnerAnno = new JSpinner(spinnerModel);
        panelCampi.add(spinnerAnno, gbc);

        panelForm.add(panelCampi, BorderLayout.CENTER);

        // Panel con i pulsanti
        panelForm.add(creaPanelPulsanti(), BorderLayout.SOUTH);

        return panelForm;
    }

    /**
     * Crea il pannello con i pulsanti di azione.
     */
    private JPanel creaPanelPulsanti() {
        JPanel panelPulsanti = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        // Pulsante Salva (per nuovi studenti)
        btnSalva = new JButton("Salva");
        btnSalva.setIcon(UIManager.getIcon("FileView.floppyDriveIcon"));
        btnSalva.addActionListener(e -> salvaStudente());
        panelPulsanti.add(btnSalva);

        // Pulsante Aggiorna (per studenti esistenti)
        btnAggiorna = new JButton("Aggiorna");
        btnAggiorna.setEnabled(false); // Abilitato solo quando si seleziona uno studente
        btnAggiorna.addActionListener(e -> aggiornaStudente());
        panelPulsanti.add(btnAggiorna);

        // Pulsante Elimina
        btnElimina = new JButton("Elimina");
        btnElimina.setEnabled(false); // Abilitato solo quando si seleziona uno studente
        btnElimina.addActionListener(e -> eliminaStudente());
        panelPulsanti.add(btnElimina);

        // Pulsante Pulisci Form
        btnPulisci = new JButton("Pulisci");
        btnPulisci.addActionListener(e -> pulisciForm());
        panelPulsanti.add(btnPulisci);

        return panelPulsanti;
    }

    /**
     * Crea il pannello con la tabella e la ricerca.
     */
    private JPanel creaPanelTabella() {
        JPanel panelTabella = new JPanel(new BorderLayout(5, 5));
        panelTabella.setBorder(new TitledBorder("Elenco Studenti"));

        // Panel ricerca
        JPanel panelRicerca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRicerca.add(new JLabel("Cerca:"));

        campoRicerca = new JTextField(25);
        campoRicerca.setToolTipText("Digita per cercare per nome o cognome");
        // Aggiunge listener per ricerca real-time
        campoRicerca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                eseguiRicerca();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                eseguiRicerca();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                eseguiRicerca();
            }
        });
        panelRicerca.add(campoRicerca);

        // Label con numero risultati
        JLabel labelRisultati = new JLabel("Digita per filtrare i risultati");
        labelRisultati.setForeground(Color.GRAY);
        panelRicerca.add(labelRisultati);

        panelTabella.add(panelRicerca, BorderLayout.NORTH);

        // Tabella studenti
        tabellaStudenti = new TabellaStudenti();

        // Aggiunge listener per selezione righe
        tabellaStudenti.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onSelezioneRiga();
            }
        });

        // Scroll pane per la tabella
        JScrollPane scrollPane = new JScrollPane(tabellaStudenti);
        scrollPane.setPreferredSize(new Dimension(700, 300));
        panelTabella.add(scrollPane, BorderLayout.CENTER);

        return panelTabella;
    }

    // ==================== GESTIONE EVENTI ====================

    /**
     * Gestisce la selezione di una riga nella tabella.
     * Popola il form con i dati dello studente selezionato.
     */
    private void onSelezioneRiga() {
        Studente studente = tabellaStudenti.getStudenteSelezionato();

        if (studente != null) {
            // Popola il form con i dati dello studente
            campoNome.setText(studente.getNome());
            campoCognome.setText(studente.getCognome());
            campoEmail.setText(studente.getEmail());
            spinnerAnno.setValue(studente.getAnno());
            idStudenteCorrente = studente.getId();

            // Abilita i pulsanti per modifica/eliminazione
            btnAggiorna.setEnabled(true);
            btnElimina.setEnabled(true);

            logger.logAzioneUtente("Selezionato studente ID: " + studente.getId());
        } else {
            // Nessuna selezione
            btnAggiorna.setEnabled(false);
            btnElimina.setEnabled(false);
        }
    }

    /**
     * Salva un nuovo studente.
     * Raccoglie i dati dal form e delega al service.
     */
    private void salvaStudente() {
        logger.logAzioneUtente("Click su Salva");

        try {
            // Raccoglie i dati dal form
            String nome = campoNome.getText();
            String cognome = campoCognome.getText();
            String email = campoEmail.getText();
            int anno = (Integer) spinnerAnno.getValue();

            // DELEGA al Service Layer - NON fa validazioni qui!
            Studente nuovoStudente = studenteService.creaStudente(nome, cognome, email, anno);

            // Aggiorna la tabella
            tabellaStudenti.aggiungiStudente(nuovoStudente);

            // Pulisce il form
            pulisciForm();

            // Mostra messaggio di successo
            mostraMessaggio("Studente salvato con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);

        } catch (ValidationException e) {
            // Errore di validazione - mostra messaggio all'utente
            logger.warning("Errore di validazione: " + e.getMessage());
            mostraErrore(e.getMessaggioUtente());
        } catch (BusinessException e) {
            // Errore di business - mostra messaggio all'utente
            logger.warning("Errore di business: " + e.getMessage());
            mostraErrore(e.getMessaggioUtente());
        } catch (Exception e) {
            // Errore imprevisto
            logger.error("Errore imprevisto durante il salvataggio", e);
            mostraErrore("Si è verificato un errore imprevisto: " + e.getMessage());
        }
    }

    /**
     * Aggiorna uno studente esistente.
     * Raccoglie i dati modificati dal form e delega al service.
     */
    private void aggiornaStudente() {
        logger.logAzioneUtente("Click su Aggiorna");

        if (idStudenteCorrente <= 0) {
            mostraErrore("Seleziona uno studente dalla tabella per modificarlo");
            return;
        }

        try {
            // Crea oggetto studente con i dati aggiornati
            Studente studente = new Studente();
            studente.setId(idStudenteCorrente);
            studente.setNome(campoNome.getText());
            studente.setCognome(campoCognome.getText());
            studente.setEmail(campoEmail.getText());
            studente.setAnno((Integer) spinnerAnno.getValue());

            // DELEGA al Service Layer
            Studente studenteAggiornato = studenteService.aggiornaStudente(studente);

            // Aggiorna la tabella
            tabellaStudenti.aggiornaStudente(studenteAggiornato);

            // Pulisce il form
            pulisciForm();

            // Mostra messaggio di successo
            mostraMessaggio("Studente aggiornato con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);

        } catch (ValidationException e) {
            logger.warning("Errore di validazione: " + e.getMessage());
            mostraErrore(e.getMessaggioUtente());
        } catch (BusinessException e) {
            logger.warning("Errore di business: " + e.getMessage());
            mostraErrore(e.getMessaggioUtente());
        } catch (Exception e) {
            logger.error("Errore imprevisto durante l'aggiornamento", e);
            mostraErrore("Si è verificato un errore imprevisto: " + e.getMessage());
        }
    }

    /**
     * Elimina uno studente dopo conferma.
     */
    private void eliminaStudente() {
        logger.logAzioneUtente("Click su Elimina");

        if (idStudenteCorrente <= 0) {
            mostraErrore("Seleziona uno studente dalla tabella per eliminarlo");
            return;
        }

        // Chiede conferma prima di eliminare
        int conferma = JOptionPane.showConfirmDialog(
            this,
            "Sei sicuro di voler eliminare questo studente?\nQuesta operazione non può essere annullata.",
            "Conferma eliminazione",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (conferma != JOptionPane.YES_OPTION) {
            logger.logAzioneUtente("Eliminazione annullata dall'utente");
            return;
        }

        try {
            // DELEGA al Service Layer
            studenteService.eliminaStudente(idStudenteCorrente);

            // Aggiorna la tabella
            tabellaStudenti.rimuoviStudente(idStudenteCorrente);

            // Pulisce il form
            pulisciForm();

            // Mostra messaggio di successo
            mostraMessaggio("Studente eliminato con successo!", "Successo", JOptionPane.INFORMATION_MESSAGE);

        } catch (BusinessException e) {
            logger.warning("Errore di business: " + e.getMessage());
            mostraErrore(e.getMessaggioUtente());
        } catch (Exception e) {
            logger.error("Errore imprevisto durante l'eliminazione", e);
            mostraErrore("Si è verificato un errore imprevisto: " + e.getMessage());
        }
    }

    /**
     * Esegue la ricerca real-time basata sul testo nel campo ricerca.
     */
    private void eseguiRicerca() {
        String testoRicerca = campoRicerca.getText().trim();

        try {
            // DELEGA al Service Layer
            List<Studente> risultati = studenteService.cercaStudentiPerNome(testoRicerca);

            // Aggiorna la tabella con i risultati
            tabellaStudenti.setDati(risultati);

            // Pulisce la selezione del form
            if (!testoRicerca.isEmpty()) {
                logger.debug("Ricerca: '" + testoRicerca + "' - " + risultati.size() + " risultati");
            }

        } catch (Exception e) {
            logger.error("Errore durante la ricerca", e);
            // Non mostra errore all'utente per la ricerca real-time
        }
    }

    /**
     * Pulisce tutti i campi del form e resetta lo stato.
     */
    private void pulisciForm() {
        campoNome.setText("");
        campoCognome.setText("");
        campoEmail.setText("");
        spinnerAnno.setValue(1);
        idStudenteCorrente = -1;

        // Deseleziona la riga nella tabella
        tabellaStudenti.deseleziona();

        // Disabilita i pulsanti di modifica/eliminazione
        btnAggiorna.setEnabled(false);
        btnElimina.setEnabled(false);

        // Mette il focus sul primo campo
        campoNome.requestFocus();

        logger.logAzioneUtente("Form pulito");
    }

    /**
     * Carica tutti gli studenti dal database nella tabella.
     */
    private void caricaDati() {
        try {
            // DELEGA al Service Layer
            List<Studente> studenti = studenteService.getTuttiStudenti();

            // Popola la tabella
            tabellaStudenti.setDati(studenti);

            logger.info("Caricati " + studenti.size() + " studenti");

        } catch (Exception e) {
            logger.error("Errore durante il caricamento dei dati", e);
            mostraErrore("Errore durante il caricamento degli studenti: " + e.getMessage());
        }
    }

    // ==================== METODI DI UTILITÀ ====================

    /**
     * Mostra un messaggio di errore all'utente.
     *
     * @param messaggio Messaggio da mostrare
     */
    private void mostraErrore(String messaggio) {
        JOptionPane.showMessageDialog(
            this,
            messaggio,
            "Errore",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Mostra un messaggio all'utente.
     *
     * @param messaggio Messaggio da mostrare
     * @param titolo Titolo della finestra di dialogo
     * @param tipo Tipo di messaggio (JOptionPane.INFORMATION_MESSAGE, etc.)
     */
    private void mostraMessaggio(String messaggio, String titolo, int tipo) {
        JOptionPane.showMessageDialog(this, messaggio, titolo, tipo);
    }
}
