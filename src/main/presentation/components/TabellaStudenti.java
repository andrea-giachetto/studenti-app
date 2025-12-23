package main.presentation.components;

import main.model.Studente;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente JTable personalizzato per la visualizzazione degli studenti.
 *
 * Questa classe appartiene al LAYER PRESENTATION.
 * È un componente riutilizzabile che gestisce la visualizzazione tabellare degli studenti.
 *
 * REGOLE FONDAMENTALI DI QUESTO LAYER:
 * 1. Si occupa SOLO della visualizzazione dei dati
 * 2. NON contiene logica di business
 * 3. NON accede direttamente al database
 * 4. Riceve dati già elaborati dal Service Layer
 *
 * Funzionalità:
 * - Visualizzazione degli studenti in formato tabellare
 * - Ordinamento delle colonne (click sull'header)
 * - Selezione righe per editing
 * - Formattazione personalizzata delle celle
 *
 * @author Sistema Gestione Studenti
 * @version 1.0
 */
public class TabellaStudenti extends JTable {

    // ==================== MODELLO DATI ====================

    /** Modello personalizzato per la tabella */
    private final StudenteTableModel modelloTabella;

    /** Sorter per l'ordinamento delle colonne */
    private TableRowSorter<StudenteTableModel> sorter;

    // ==================== COSTANTI ====================

    /** Altezza delle righe della tabella */
    private static final int ALTEZZA_RIGA = 25;

    /** Nomi delle colonne */
    private static final String[] NOMI_COLONNE = {
        "ID", "Nome", "Cognome", "Email", "Anno", "Data Registrazione"
    };

    // ==================== COSTRUTTORE ====================

    /**
     * Costruttore che inizializza la tabella con le configurazioni di default.
     */
    public TabellaStudenti() {
        super();

        // Crea e imposta il modello personalizzato
        this.modelloTabella = new StudenteTableModel();
        setModel(modelloTabella);

        // Configura l'aspetto della tabella
        configuraAspetto();

        // Configura l'ordinamento
        configuraSorter();

        // Configura le larghezze delle colonne
        configuraLarghezzeColonne();

        // Configura i renderer personalizzati
        configuraRenderer();
    }

    // ==================== METODI PUBBLICI ====================

    /**
     * Imposta i dati da visualizzare nella tabella.
     * Questo metodo sostituisce completamente i dati esistenti.
     *
     * @param studenti Lista di studenti da visualizzare
     */
    public void setDati(List<Studente> studenti) {
        modelloTabella.setStudenti(studenti);
        // Reset della selezione quando cambiano i dati
        clearSelection();
    }

    /**
     * Aggiunge uno studente alla tabella.
     *
     * @param studente Studente da aggiungere
     */
    public void aggiungiStudente(Studente studente) {
        modelloTabella.aggiungiStudente(studente);
    }

    /**
     * Aggiorna uno studente nella tabella.
     *
     * @param studente Studente con i dati aggiornati
     */
    public void aggiornaStudente(Studente studente) {
        modelloTabella.aggiornaStudente(studente);
    }

    /**
     * Rimuove uno studente dalla tabella.
     *
     * @param id ID dello studente da rimuovere
     */
    public void rimuoviStudente(int id) {
        modelloTabella.rimuoviStudente(id);
    }

    /**
     * Restituisce lo studente attualmente selezionato nella tabella.
     *
     * @return Studente selezionato o null se nessuna selezione
     */
    public Studente getStudenteSelezionato() {
        int rigaVista = getSelectedRow();
        if (rigaVista == -1) {
            return null;
        }

        // Converte l'indice della vista all'indice del modello (per l'ordinamento)
        int rigaModello = convertRowIndexToModel(rigaVista);
        return modelloTabella.getStudenteAtRow(rigaModello);
    }

    /**
     * Restituisce l'ID dello studente selezionato.
     *
     * @return ID dello studente selezionato o -1 se nessuna selezione
     */
    public int getIdStudenteSelezionato() {
        Studente studente = getStudenteSelezionato();
        return studente != null ? studente.getId() : -1;
    }

    /**
     * Deseleziona tutte le righe della tabella.
     */
    public void deseleziona() {
        clearSelection();
    }

    /**
     * Seleziona la riga corrispondente a uno studente.
     *
     * @param id ID dello studente da selezionare
     */
    public void selezionaStudente(int id) {
        int rigaModello = modelloTabella.getRowById(id);
        if (rigaModello != -1) {
            int rigaVista = convertRowIndexToView(rigaModello);
            setRowSelectionInterval(rigaVista, rigaVista);
            scrollRectToVisible(getCellRect(rigaVista, 0, true));
        }
    }

    /**
     * Aggiorna la visualizzazione della tabella.
     */
    public void aggiorna() {
        modelloTabella.fireTableDataChanged();
    }

    // ==================== METODI DI CONFIGURAZIONE PRIVATI ====================

    /**
     * Configura l'aspetto generale della tabella.
     */
    private void configuraAspetto() {
        // Altezza delle righe
        setRowHeight(ALTEZZA_RIGA);

        // Selezione singola
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Colori alternati per le righe (zebra striping)
        setFillsViewportHeight(true);

        // Griglia
        setShowGrid(true);
        setGridColor(new Color(230, 230, 230));

        // Font
        setFont(new Font("SansSerif", Font.PLAIN, 12));

        // Header
        getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        getTableHeader().setBackground(new Color(240, 240, 240));
        getTableHeader().setReorderingAllowed(false);

        // Colore selezione
        setSelectionBackground(new Color(184, 207, 229));
        setSelectionForeground(Color.BLACK);
    }

    /**
     * Configura il sorter per l'ordinamento delle colonne.
     */
    private void configuraSorter() {
        sorter = new TableRowSorter<>(modelloTabella);
        setRowSorter(sorter);

        // Ordina inizialmente per cognome (colonna 2)
        sorter.toggleSortOrder(2);
    }

    /**
     * Configura le larghezze preferite delle colonne.
     */
    private void configuraLarghezzeColonne() {
        // ID - colonna stretta
        getColumnModel().getColumn(0).setPreferredWidth(50);
        getColumnModel().getColumn(0).setMaxWidth(70);

        // Nome
        getColumnModel().getColumn(1).setPreferredWidth(120);

        // Cognome
        getColumnModel().getColumn(2).setPreferredWidth(120);

        // Email - colonna più larga
        getColumnModel().getColumn(3).setPreferredWidth(200);

        // Anno - colonna stretta
        getColumnModel().getColumn(4).setPreferredWidth(50);
        getColumnModel().getColumn(4).setMaxWidth(70);

        // Data registrazione
        getColumnModel().getColumn(5).setPreferredWidth(120);
    }

    /**
     * Configura i renderer personalizzati per le celle.
     */
    private void configuraRenderer() {
        // Renderer per centrare ID e Anno
        DefaultTableCellRenderer centeredRenderer = new DefaultTableCellRenderer();
        centeredRenderer.setHorizontalAlignment(JLabel.CENTER);

        getColumnModel().getColumn(0).setCellRenderer(centeredRenderer); // ID
        getColumnModel().getColumn(4).setCellRenderer(centeredRenderer); // Anno
        getColumnModel().getColumn(5).setCellRenderer(centeredRenderer); // Data

        // Renderer con zebra striping per le altre colonne
        DefaultTableCellRenderer zebraRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                if (!isSelected) {
                    // Righe alternate grigio chiaro / bianco
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(245, 245, 245));
                    }
                }

                return c;
            }
        };

        // Applica lo zebra renderer alle colonne testo
        getColumnModel().getColumn(1).setCellRenderer(zebraRenderer); // Nome
        getColumnModel().getColumn(2).setCellRenderer(zebraRenderer); // Cognome
        getColumnModel().getColumn(3).setCellRenderer(zebraRenderer); // Email
    }

    // ==================== INNER CLASS: MODELLO TABELLA ====================

    /**
     * Modello dati personalizzato per la tabella degli studenti.
     *
     * Estende AbstractTableModel per avere controllo completo sulla
     * rappresentazione dei dati.
     */
    private static class StudenteTableModel extends AbstractTableModel {

        /** Lista degli studenti */
        private List<Studente> studenti = new ArrayList<>();

        /**
         * Imposta la lista completa degli studenti.
         *
         * @param studenti Nuova lista di studenti
         */
        public void setStudenti(List<Studente> studenti) {
            this.studenti = studenti != null ? new ArrayList<>(studenti) : new ArrayList<>();
            fireTableDataChanged();
        }

        /**
         * Aggiunge uno studente alla lista.
         *
         * @param studente Studente da aggiungere
         */
        public void aggiungiStudente(Studente studente) {
            studenti.add(studente);
            fireTableRowsInserted(studenti.size() - 1, studenti.size() - 1);
        }

        /**
         * Aggiorna uno studente esistente.
         *
         * @param studente Studente con i dati aggiornati
         */
        public void aggiornaStudente(Studente studente) {
            for (int i = 0; i < studenti.size(); i++) {
                if (studenti.get(i).getId() == studente.getId()) {
                    studenti.set(i, studente);
                    fireTableRowsUpdated(i, i);
                    return;
                }
            }
        }

        /**
         * Rimuove uno studente dalla lista.
         *
         * @param id ID dello studente da rimuovere
         */
        public void rimuoviStudente(int id) {
            for (int i = 0; i < studenti.size(); i++) {
                if (studenti.get(i).getId() == id) {
                    studenti.remove(i);
                    fireTableRowsDeleted(i, i);
                    return;
                }
            }
        }

        /**
         * Restituisce lo studente alla riga specificata.
         *
         * @param row Indice della riga
         * @return Studente alla riga specificata
         */
        public Studente getStudenteAtRow(int row) {
            if (row >= 0 && row < studenti.size()) {
                return studenti.get(row);
            }
            return null;
        }

        /**
         * Trova la riga corrispondente a un ID studente.
         *
         * @param id ID dello studente
         * @return Indice della riga o -1 se non trovato
         */
        public int getRowById(int id) {
            for (int i = 0; i < studenti.size(); i++) {
                if (studenti.get(i).getId() == id) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        public int getRowCount() {
            return studenti.size();
        }

        @Override
        public int getColumnCount() {
            return NOMI_COLONNE.length;
        }

        @Override
        public String getColumnName(int column) {
            return NOMI_COLONNE[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 0: return Integer.class; // ID
                case 4: return Integer.class; // Anno
                default: return String.class;
            }
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            // La tabella è di sola lettura
            return false;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            if (rowIndex < 0 || rowIndex >= studenti.size()) {
                return null;
            }

            Studente studente = studenti.get(rowIndex);

            return switch (columnIndex) {
                case 0 -> studente.getId();
                case 1 -> studente.getNome();
                case 2 -> studente.getCognome();
                case 3 -> studente.getEmail();
                case 4 -> studente.getAnno();
                case 5 -> studente.getDataRegistrazioneFormattata();
                default -> null;
            };
        }
    }
}
