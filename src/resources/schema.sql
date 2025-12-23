-- ============================================================================
-- SCHEMA DATABASE - Sistema Gestione Studenti
-- ============================================================================
-- Questo file contiene lo schema del database SQLite per l'applicazione.
--
-- ARCHITETTURA: Appartiene al LAYER INFRASTRUCTURE
--
-- NOTE:
-- - SQLite utilizza INTEGER PRIMARY KEY AUTOINCREMENT per ID auto-incrementali
-- - Le foreign keys devono essere abilitate con: PRAGMA foreign_keys = ON
-- - TEXT è il tipo stringa principale in SQLite
-- - DATE viene memorizzato come TEXT nel formato YYYY-MM-DD
-- ============================================================================

-- Abilita il supporto per le foreign keys
PRAGMA foreign_keys = ON;

-- ============================================================================
-- TABELLA: studenti
-- ============================================================================
-- Memorizza i dati anagrafici degli studenti.
-- È la tabella principale del sistema.
--
-- Vincoli:
-- - id: chiave primaria auto-incrementale
-- - email: deve essere univoca (non possono esistere due studenti con la stessa email)
-- - anno: rappresenta l'anno di corso (1-5)
-- - data_registrazione: data di iscrizione nel sistema
-- ============================================================================
CREATE TABLE IF NOT EXISTS studenti (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL,
    cognome TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    anno INTEGER NOT NULL,
    data_registrazione DATE NOT NULL
);

-- Indice per velocizzare le ricerche per email
CREATE INDEX IF NOT EXISTS idx_studenti_email ON studenti(email);

-- Indice per velocizzare le ricerche per nome/cognome
CREATE INDEX IF NOT EXISTS idx_studenti_nome ON studenti(nome, cognome);

-- ============================================================================
-- TABELLA: voti (per future estensioni)
-- ============================================================================
-- Memorizza i voti degli studenti nelle varie materie.
-- Questa tabella è predisposta per future estensioni del sistema.
--
-- Vincoli:
-- - studente_id: foreign key verso la tabella studenti
-- - ON DELETE CASCADE: se uno studente viene eliminato, anche i suoi voti vengono eliminati
-- ============================================================================
CREATE TABLE IF NOT EXISTS voti (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    studente_id INTEGER NOT NULL,
    materia TEXT NOT NULL,
    valore REAL NOT NULL,
    data_voto DATE NOT NULL,
    note TEXT,
    FOREIGN KEY (studente_id) REFERENCES studenti(id) ON DELETE CASCADE
);

-- Indice per velocizzare le ricerche di voti per studente
CREATE INDEX IF NOT EXISTS idx_voti_studente ON voti(studente_id);

-- Indice per velocizzare le ricerche di voti per materia
CREATE INDEX IF NOT EXISTS idx_voti_materia ON voti(materia);

-- ============================================================================
-- DATI DI ESEMPIO
-- ============================================================================
-- Inserisce alcuni studenti di esempio per facilitare il testing.
-- Questi dati vengono inseriti solo se la tabella è vuota.
-- ============================================================================

-- Inserimento studenti di esempio
INSERT OR IGNORE INTO studenti (nome, cognome, email, anno, data_registrazione) VALUES
    ('Mario', 'Rossi', 'mario.rossi@email.it', 1, '2024-09-01'),
    ('Giulia', 'Bianchi', 'giulia.bianchi@email.it', 2, '2024-09-02'),
    ('Luca', 'Verdi', 'luca.verdi@email.it', 3, '2024-09-03'),
    ('Sara', 'Neri', 'sara.neri@email.it', 4, '2024-09-04'),
    ('Andrea', 'Gialli', 'andrea.gialli@email.it', 5, '2024-09-05');

-- ============================================================================
-- QUERY UTILI (per riferimento)
-- ============================================================================

-- Seleziona tutti gli studenti ordinati per cognome
-- SELECT * FROM studenti ORDER BY cognome, nome;

-- Cerca studenti per nome o cognome (case insensitive)
-- SELECT * FROM studenti WHERE LOWER(nome) LIKE LOWER('%mario%') OR LOWER(cognome) LIKE LOWER('%mario%');

-- Verifica se un'email esiste
-- SELECT COUNT(*) FROM studenti WHERE email = 'mario.rossi@email.it';

-- Verifica se un'email esiste escludendo un determinato ID (per update)
-- SELECT COUNT(*) FROM studenti WHERE email = 'mario.rossi@email.it' AND id != 1;

-- Conta studenti per anno di corso
-- SELECT anno, COUNT(*) as totale FROM studenti GROUP BY anno ORDER BY anno;

-- Studenti registrati nell'ultimo mese
-- SELECT * FROM studenti WHERE data_registrazione >= date('now', '-1 month');
