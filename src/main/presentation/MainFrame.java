package main.presentation;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.UIManager;

import main.infrastructure.DatabaseConnection;
import main.infrastructure.Logger;

/**
 * Finestra principale dell'applicazione di Gestione Studenti.
 *
 * Questa classe appartiene al LAYER PRESENTATION.
 * È il punto di ingresso grafico dell'applicazione e contiene
 * la navigazione tra le diverse schermate.
 *
 * REGOLE FONDAMENTALI DI QUESTO LAYER:
 * 1. Si occupa SOLO della struttura principale della GUI
 * 2. NON contiene logica di business
 * 3. NON accede direttamente al database
 * 4. Gestisce la navigazione tra schermate
 *
 * Funzionalità:
 * - Finestra principale con menu e barra di stato
 * - CardLayout per navigazione tra schermate
 * - Gestione chiusura applicazione (cleanup risorse)
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class MainFrame extends JFrame {

    // ==================== COSTANTI ====================

    /** Titolo della finestra */
    private static final String TITOLO_APPLICAZIONE = "Sistema Gestione Studenti";

    /** Larghezza predefinita della finestra */
    private static final int LARGHEZZA_DEFAULT = 900;

    /** Altezza predefinita della finestra */
    private static final int ALTEZZA_DEFAULT = 650;

    // ==================== COMPONENTI ====================

    /** Layout per la navigazione tra schermate */
    private CardLayout cardLayout;

    /** Pannello principale che contiene le schermate */
    private JPanel pannelloPrincipale;

    /** Barra di stato in basso */
    private JLabel labelStato;

    /** Logger per tracciamento */
    private final Logger logger;

    // ==================== IDENTIFICATORI SCHERMATE ====================

    /** ID schermata gestione studenti */
    private static final String SCHERMATA_STUDENTI = "STUDENTI";

    // ==================== COSTRUTTORE ====================

    /**
     * Costruttore che inizializza la finestra principale.
     */
    public MainFrame() {
        super(TITOLO_APPLICAZIONE);
        this.logger = Logger.getIstanza();

        // Configura la finestra
        configuraFinestra();

        // Costruisce l'interfaccia
        costruisciInterfaccia();

        // Gestisce la chiusura
        configuraChiusura();

        logger.info("MainFrame inizializzato");
    }

    // ==================== CONFIGURAZIONE ====================

    /**
     * Configura le proprietà della finestra.
     */
    private void configuraFinestra() {
        // Dimensioni
        setSize(LARGHEZZA_DEFAULT, ALTEZZA_DEFAULT);
        setMinimumSize(new Dimension(800, 500));

        // Posizione centrata
        setLocationRelativeTo(null);

        // Look and Feel di sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warning("Impossibile impostare il Look and Feel di sistema: " + e.getMessage());
        }

        // Icona dell'applicazione (se disponibile)
        // setIconImage(new ImageIcon("icon.png").getImage());
    }

    /**
     * Costruisce tutti i componenti dell'interfaccia.
     */
    private void costruisciInterfaccia() {
        // Layout principale della finestra
        setLayout(new BorderLayout());

        // Menu bar
        setJMenuBar(creaMenuBar());

        // Pannello principale con CardLayout
        cardLayout = new CardLayout();
        pannelloPrincipale = new JPanel(cardLayout);

        // Aggiunge le schermate
        pannelloPrincipale.add(new SchermataStudenti(), SCHERMATA_STUDENTI);

        add(pannelloPrincipale, BorderLayout.CENTER);

        // Barra di stato
        add(creaBarraStato(), BorderLayout.SOUTH);

        // Mostra la schermata studenti di default
        cardLayout.show(pannelloPrincipale, SCHERMATA_STUDENTI);
        aggiornaStato("Pronto");
    }

    /**
     * Crea la barra dei menu.
     */
    private JMenuBar creaMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menu File
        JMenu menuFile = new JMenu("File");
        menuFile.setMnemonic('F');

        JMenuItem itemEsci = new JMenuItem("Esci");
        itemEsci.setMnemonic('E');
        itemEsci.setAccelerator(KeyStroke.getKeyStroke("alt F4"));
        itemEsci.addActionListener(e -> chiudiApplicazione());
        menuFile.add(itemEsci);

        menuBar.add(menuFile);

        // Menu Visualizza
        JMenu menuVisualizza = new JMenu("Visualizza");
        menuVisualizza.setMnemonic('V');

        JMenuItem itemStudenti = new JMenuItem("Gestione Studenti");
        itemStudenti.setMnemonic('S');
        itemStudenti.addActionListener(e -> mostraSchermata(SCHERMATA_STUDENTI));
        menuVisualizza.add(itemStudenti);

        menuBar.add(menuVisualizza);

        // Menu Aiuto
        JMenu menuAiuto = new JMenu("Aiuto");
        menuAiuto.setMnemonic('A');

        JMenuItem itemInfo = new JMenuItem("Informazioni");
        itemInfo.setMnemonic('I');
        itemInfo.addActionListener(e -> mostraInformazioni());
        menuAiuto.add(itemInfo);

        menuBar.add(menuAiuto);

        return menuBar;
    }

    /**
     * Crea la barra di stato in basso.
     */
    private JPanel creaBarraStato() {
        JPanel panelStato = new JPanel(new BorderLayout());
        panelStato.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(3, 10, 3, 10)
        ));

        labelStato = new JLabel("Pronto");
        labelStato.setFont(new Font("SansSerif", Font.PLAIN, 11));
        panelStato.add(labelStato, BorderLayout.WEST);

        // Info connessione database
        JLabel labelDb = new JLabel("Database: SQLite (studenti.db)");
        labelDb.setFont(new Font("SansSerif", Font.PLAIN, 11));
        labelDb.setForeground(Color.GRAY);
        panelStato.add(labelDb, BorderLayout.EAST);

        return panelStato;
    }

    /**
     * Configura il comportamento alla chiusura della finestra.
     */
    private void configuraChiusura() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                chiudiApplicazione();
            }
        });
    }

    // ==================== NAVIGAZIONE ====================

    /**
     * Mostra una schermata specifica.
     *
     * @param idSchermata Identificatore della schermata
     */
    public void mostraSchermata(String idSchermata) {
        cardLayout.show(pannelloPrincipale, idSchermata);
        logger.logAzioneUtente("Navigazione a: " + idSchermata);
    }

    /**
     * Aggiorna il messaggio nella barra di stato.
     *
     * @param messaggio Messaggio da visualizzare
     */
    public void aggiornaStato(String messaggio) {
        labelStato.setText(messaggio);
    }

    // ==================== AZIONI ====================

    /**
     * Mostra la finestra di dialogo con le informazioni dell'applicazione.
     */
    private void mostraInformazioni() {
        String messaggio = """
            Sistema Gestione Studenti
            Versione 1.0

            Architettura a 4 livelli:
            - Presentation Layer (GUI Swing)
            - Business Logic Layer (Service)
            - Data Access Layer (DAO)
            - Infrastructure Layer (Database, Logger)

            Sviluppato per scopi didattici.
            """;

        JOptionPane.showMessageDialog(
            this,
            messaggio,
            "Informazioni",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Chiude l'applicazione in modo sicuro.
     * Chiede conferma e rilascia le risorse.
     */
    private void chiudiApplicazione() {
        int conferma = JOptionPane.showConfirmDialog(
            this,
            "Sei sicuro di voler uscire?",
            "Conferma uscita",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (conferma == JOptionPane.YES_OPTION) {
            logger.info("Chiusura applicazione richiesta dall'utente");

            // Chiude la connessione al database
            try {
                DatabaseConnection.getIstanza().close();
                logger.info("Risorse rilasciate correttamente");
            } catch (Exception e) {
                logger.error("Errore durante il rilascio delle risorse", e);
            }

            // Termina l'applicazione
            dispose();
            System.exit(0);
        }
    }
}
