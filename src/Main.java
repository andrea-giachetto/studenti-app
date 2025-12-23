import main.infrastructure.Logger;
import main.presentation.MainFrame;

import javax.swing.*;

/**
 * Classe principale dell'applicazione Sistema Gestione Studenti.
 *
 * Punto di ingresso dell'applicazione.
 * Avvia l'interfaccia grafica nel thread EDT (Event Dispatch Thread) di Swing.
 *
 * ARCHITETTURA A 4 LIVELLI (4-Tier Architecture):
 *
 * ┌─────────────────────────────────────────────────────────────┐
 * │                   PRESENTATION LAYER                        │
 * │           (MainFrame, SchermataStudenti, TabellaStudenti)   │
 * │                  GUI con Java Swing                         │
 * └─────────────────────────────────────────────────────────────┘
 *                              │
 *                              ▼
 * ┌─────────────────────────────────────────────────────────────┐
 * │                 BUSINESS LOGIC LAYER                        │
 * │                   (StudenteService)                         │
 * │         Validazioni, regole di business, coordinamento      │
 * └─────────────────────────────────────────────────────────────┘
 *                              │
 *                              ▼
 * ┌─────────────────────────────────────────────────────────────┐
 * │                  DATA ACCESS LAYER                          │
 * │                    (StudenteDAO)                            │
 * │            Operazioni CRUD con PreparedStatement            │
 * └─────────────────────────────────────────────────────────────┘
 *                              │
 *                              ▼
 * ┌─────────────────────────────────────────────────────────────┐
 * │                 INFRASTRUCTURE LAYER                        │
 * │       (DatabaseConnection, Logger, EmailService)            │
 * │           SQLite, logging su file, notifiche email          │
 * └─────────────────────────────────────────────────────────────┘
 *
 * FLUSSO DELLE CHIAMATE:
 * - Le chiamate scendono dall'alto verso il basso (mai il contrario)
 * - Ogni layer comunica SOLO con il layer immediatamente sottostante
 * - NON sono permessi "salti" di layer (es: Presentation → DAO)
 *
 * SEPARAZIONE DELLE RESPONSABILITÀ:
 * - Presentation: SOLO visualizzazione e raccolta input
 * - Business Logic: SOLO validazioni e regole di business
 * - Data Access: SOLO query SQL e mapping oggetti
 * - Infrastructure: SOLO servizi di supporto (DB, log, email)
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class Main {

    /**
     * Metodo main - punto di ingresso dell'applicazione.
     *
     * Inizializza il logger e avvia l'interfaccia grafica
     * nel thread EDT (Event Dispatch Thread) di Swing per
     * garantire la thread-safety delle operazioni GUI.
     *
     * @param args Argomenti da linea di comando (non utilizzati)
     */
    public static void main(String[] args) {
        // Ottiene il logger per registrare l'avvio
        Logger logger = Logger.getIstanza();
        logger.info("=== AVVIO APPLICAZIONE ===");
        logger.info("Sistema Gestione Studenti v1.0");

        // Avvia l'interfaccia grafica nel thread EDT
        // Questo è il modo corretto per avviare applicazioni Swing
        SwingUtilities.invokeLater(() -> {
            try {
                logger.info("Inizializzazione interfaccia grafica...");

                // Imposta il Look and Feel nativo del sistema operativo
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    logger.debug("Look and Feel impostato: " + UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    logger.warning("Impossibile impostare il Look and Feel di sistema: " + e.getMessage());
                    // Continua con il Look and Feel di default
                }

                // Crea e mostra la finestra principale
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);

                logger.info("Applicazione avviata con successo");
                logger.info("Interfaccia grafica visualizzata");

            } catch (Exception e) {
                // Errore critico durante l'avvio
                logger.error("ERRORE CRITICO durante l'avvio dell'applicazione", e);

                // Mostra un messaggio di errore all'utente
                JOptionPane.showMessageDialog(
                    null,
                    "Errore durante l'avvio dell'applicazione:\n" + e.getMessage() +
                    "\n\nControllare il file app.log per dettagli.",
                    "Errore di Avvio",
                    JOptionPane.ERROR_MESSAGE
                );

                // Termina l'applicazione
                System.exit(1);
            }
        });
    }
}
