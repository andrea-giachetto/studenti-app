# Sistema Gestione Studenti

Applicazione Java per la gestione di studenti implementata con architettura a 4 livelli (4-tier architecture).

## Descrizione

Questo progetto è un sistema completo per la gestione degli studenti che permette di:
- Inserire nuovi studenti con validazione dei dati
- Visualizzare l'elenco degli studenti in una tabella ordinabile
- Modificare i dati degli studenti esistenti
- Eliminare studenti (con conferma)
- Cercare studenti per nome/cognome in tempo reale

## Architettura a 4 Livelli

L'applicazione segue rigorosamente il pattern dell'architettura a livelli (Layered Architecture):

```
┌─────────────────────────────────────────────────────────────┐
│                   PRESENTATION LAYER                        │
│           (MainFrame, SchermataStudenti, TabellaStudenti)   │
│                  GUI con Java Swing                         │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                 BUSINESS LOGIC LAYER                        │
│                   (StudenteService)                         │
│         Validazioni, regole di business, coordinamento      │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                  DATA ACCESS LAYER                          │
│                    (StudenteDAO)                            │
│            Operazioni CRUD con PreparedStatement            │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                 INFRASTRUCTURE LAYER                        │
│       (DatabaseConnection, Logger, EmailService)            │
│           SQLite, logging su file, notifiche email          │
└─────────────────────────────────────────────────────────────┘
```

### Regole di Comunicazione tra Layer

1. **Flusso unidirezionale**: Le chiamate vanno sempre dall'alto verso il basso
2. **Nessun salto di layer**: Ogni layer comunica SOLO con il layer immediatamente sottostante
3. **Separazione delle responsabilità**:
   - **Presentation**: Solo visualizzazione e raccolta input utente
   - **Business Logic**: Validazioni, regole di business, coordinamento
   - **Data Access**: Query SQL e mapping oggetti
   - **Infrastructure**: Servizi di supporto (database, log, email)

## Struttura del Progetto

```
studenti-app/
├── pom.xml                            # Configurazione Maven
├── README.md                          # Questo file
├── .gitignore                         # File da ignorare in Git
└── src/
    ├── Main.java                      # Punto di ingresso dell'applicazione
    ├── main/
    │   ├── model/                     # Entità di dominio
    │   │   ├── Studente.java          # Classe modello studente
    │   │   └── Voto.java              # Classe modello voto (per estensioni future)
    │   ├── presentation/              # Layer GUI
    │   │   ├── MainFrame.java         # Finestra principale con navigazione
    │   │   ├── SchermataStudenti.java # Form e tabella gestione studenti
    │   │   └── components/
    │   │       └── TabellaStudenti.java # Componente tabella personalizzato
    │   ├── service/                   # Layer Business Logic
    │   │   ├── StudenteService.java   # Logica di business e validazioni
    │   │   └── exception/
    │   │       ├── ValidationException.java  # Eccezione per errori validazione
    │   │       └── BusinessException.java    # Eccezione per violazioni business
    │   ├── dao/                       # Layer Data Access
    │   │   └── StudenteDAO.java       # Operazioni CRUD sul database
    │   └── infrastructure/            # Layer Infrastructure
    │       ├── DatabaseConnection.java # Connessione SQLite (Singleton)
    │       ├── Logger.java            # Sistema di logging su file
    │       └── EmailService.java      # Servizio email (simulato)
    └── resources/
        └── schema.sql                 # Script creazione database
```

## Requisiti di Sistema

- **Java**: JDK 17 o superiore
- **Maven**: 3.6 o superiore (opzionale, ma consigliato)
- **Sistema Operativo**: Windows, macOS, Linux

### Verifica Requisiti

```bash
# Verifica versione Java
java -version

# Verifica versione Maven
mvn -version
```

---

## Installazione e Configurazione

### Metodo 1: Con Maven (Consigliato)

Maven gestisce automaticamente il download delle dipendenze.

#### Passo 1: Clona o scarica il progetto

```bash
# Se usi Git
git clone <repository-url>
cd studenti-app

# Oppure estrai l'archivio ZIP nella cartella desiderata
```

#### Passo 2: Installa le dipendenze

```bash
# Dalla directory del progetto
mvn clean install
```

Questo comando:
- Scarica automaticamente il driver SQLite JDBC
- Compila tutti i file Java
- Crea il file JAR dell'applicazione

#### Passo 3: Esegui l'applicazione

```bash
# Metodo 1: Usando Maven exec
mvn exec:java

# Metodo 2: Eseguendo il JAR generato
java -jar target/studenti-app-1.0-SNAPSHOT-with-dependencies.jar
```

### Metodo 2: Senza Maven (Manuale)

Se non hai Maven installato, puoi configurare manualmente le dipendenze.

#### Passo 1: Scarica il driver SQLite JDBC

1. Vai su [Maven Repository - SQLite JDBC](https://mvnrepository.com/artifact/org.xerial/sqlite-jdbc/3.44.1.0)
2. Clicca su "Files" → "jar" per scaricare `sqlite-jdbc-3.44.1.0.jar`
3. Crea una cartella `lib` nella root del progetto
4. Copia il JAR scaricato nella cartella `lib`

```bash
# Struttura dopo il download
studenti-app/
├── lib/
│   └── sqlite-jdbc-3.44.1.0.jar
├── src/
│   └── ...
└── ...
```

#### Passo 2: Compila il progetto

```bash
# Crea la directory di output
mkdir -p out

# Compila tutti i file Java
# Su macOS/Linux:
javac -cp "lib/*" -d out $(find src -name "*.java")

# Su Windows (PowerShell):
javac -cp "lib\*" -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
```

#### Passo 3: Esegui l'applicazione

```bash
# Su macOS/Linux:
java -cp "out:lib/*" Main

# Su Windows:
java -cp "out;lib\*" Main
```

### Metodo 3: Con IDE (IntelliJ IDEA / Eclipse / VS Code)

#### IntelliJ IDEA

1. **Apri il progetto**:
   - File → Open → Seleziona la cartella `studenti-app`
   - IntelliJ riconoscerà automaticamente il `pom.xml`

2. **Importa come progetto Maven**:
   - Quando richiesto, clicca "Import Maven Projects"
   - Oppure: Click destro su `pom.xml` → "Add as Maven Project"

3. **Attendi il download delle dipendenze**:
   - IntelliJ scaricherà automaticamente sqlite-jdbc
   - Verifica nella barra di stato che il processo sia completato

4. **Esegui l'applicazione**:
   - Apri `src/Main.java`
   - Click destro → "Run 'Main.main()'"
   - Oppure premi `Shift + F10`

#### Eclipse

1. **Importa il progetto**:
   - File → Import → Maven → Existing Maven Projects
   - Seleziona la cartella `studenti-app`
   - Clicca "Finish"

2. **Aggiorna il progetto Maven**:
   - Click destro sul progetto → Maven → Update Project
   - Seleziona il progetto e clicca "OK"

3. **Esegui l'applicazione**:
   - Click destro su `Main.java` → Run As → Java Application

#### VS Code

1. **Installa le estensioni necessarie**:
   - Extension Pack for Java
   - Maven for Java

2. **Apri la cartella del progetto**:
   - File → Open Folder → Seleziona `studenti-app`

3. **Le dipendenze vengono scaricate automaticamente**

4. **Esegui l'applicazione**:
   - Apri `Main.java`
   - Clicca "Run" sopra il metodo `main`

---

## Comandi Maven Utili

```bash
# Pulisce la directory target
mvn clean

# Compila il progetto
mvn compile

# Compila e crea il JAR
mvn package

# Compila, testa e installa nel repository locale
mvn install

# Esegue l'applicazione
mvn exec:java

# Mostra l'albero delle dipendenze
mvn dependency:tree

# Scarica i sorgenti delle dipendenze (utile per debug)
mvn dependency:sources
```

---

## Risoluzione Problemi

### Errore: "Driver SQLite JDBC non trovato"

**Causa**: Il driver non è nel classpath.

**Soluzione con Maven**:
```bash
mvn clean install
```

**Soluzione manuale**:
1. Verifica che `sqlite-jdbc-3.44.1.0.jar` sia nella cartella `lib`
2. Verifica il comando di esecuzione (usa `:` su Linux/macOS, `;` su Windows)

### Errore: "java: error: release version 17 not supported"

**Causa**: Versione Java troppo vecchia.

**Soluzione**:
1. Installa JDK 17 o superiore
2. Imposta `JAVA_HOME` correttamente
3. Verifica con `java -version`

### Errore: "Could not find or load main class Main"

**Causa**: Classpath non configurato correttamente.

**Soluzione**:
```bash
# Verifica la struttura delle directory
ls -la out/

# Il file Main.class deve essere in out/
# I package devono essere in out/main/...
```

### L'applicazione non si avvia (nessun errore)

**Causa**: Problema con il thread grafico.

**Soluzione**:
- Verifica che non ci siano altre istanze in esecuzione
- Prova a eseguire da terminale per vedere eventuali errori

---

## Funzionalità Implementate

### Validazioni (Business Layer)

| Campo | Regole |
|-------|--------|
| Nome | Obbligatorio, 2-50 caratteri, solo lettere |
| Cognome | Obbligatorio, 2-50 caratteri, solo lettere |
| Email | Obbligatorio, formato valido, univoco nel sistema |
| Anno | Obbligatorio, valore tra 1 e 5 |

### Regole di Business

- Prima lettera di nome e cognome automaticamente maiuscola
- Email normalizzata in minuscolo
- Data di registrazione impostata automaticamente alla data corrente
- Verifica unicità email prima dell'inserimento
- Email di benvenuto inviata dopo la registrazione (simulata)
- Conferma richiesta prima dell'eliminazione

### Interfaccia Utente

- Form per inserimento/modifica dati
- Tabella con ordinamento per colonne (click sull'intestazione)
- Ricerca real-time per nome/cognome
- Selezione riga per popolare il form
- Messaggi di errore/successo con icone appropriate
- Pulizia automatica del form dopo operazioni riuscite

---

## File Generati dall'Applicazione

| File | Descrizione |
|------|-------------|
| `studenti.db` | Database SQLite con tutti i dati |
| `app.log` | File di log con tracciamento operazioni |

Questi file vengono creati nella directory da cui viene eseguita l'applicazione.

---

## Dati di Esempio

Al primo avvio, il database viene popolato con 5 studenti di esempio:

| Nome | Cognome | Email | Anno |
|------|---------|-------|------|
| Mario | Rossi | mario.rossi@email.it | 1 |
| Giulia | Bianchi | giulia.bianchi@email.it | 2 |
| Luca | Verdi | luca.verdi@email.it | 3 |
| Sara | Neri | sara.neri@email.it | 4 |
| Andrea | Gialli | andrea.gialli@email.it | 5 |

---

## Pattern Utilizzati

- **Layered Architecture**: Separazione in 4 livelli
- **DAO (Data Access Object)**: Astrazione accesso dati
- **Singleton**: DatabaseConnection, Logger, EmailService
- **MVC-like**: Separazione tra View (Presentation) e Controller/Model (Service + DAO)

---

## Note per lo Sviluppo

### Aggiungere una Nuova Funzionalità

1. Se richiede nuovi dati, modificare il **Model Layer**
2. Aggiungere query nel **DAO Layer**
3. Implementare logica e validazioni nel **Service Layer**
4. Creare/modificare componenti nel **Presentation Layer**

### Best Practices

- NON saltare mai i layer (es: GUI → DAO è vietato)
- Tutte le validazioni vanno nel Service Layer
- Tutte le query SQL vanno nel DAO Layer
- Il Presentation Layer si limita a visualizzare e raccogliere input

---

## Autore

Sistema Gestione Studenti - Progetto Didattico ITS

## Licenza

Questo progetto è rilasciato per scopi didattici.
