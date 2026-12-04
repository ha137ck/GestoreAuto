package it.ha137ck.gestoreauto.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class DatabaseManager {

    // Cartella dei dati (database e foto): ~/.gestoreauto per l'app impacchettata (il launcher di jpackage imposta
    // jpackage.app-path), ~/.gestoreauto/sviluppo da IntelliJ o javafx:run, così le prove non finiscono nei dati veri
    public static final Path CARTELLA_DATI = cartellaDati();

    // La proprietà di sistema gestoreauto.db sostituisce il file del database (la usano i test)
    private static final String URL = "jdbc:sqlite:" + percorsoDatabase() + "?foreign_keys=on";

    private static Path cartellaDati() {
        Path base = Path.of(System.getProperty("user.home"), ".gestoreauto");
        return System.getProperty("jpackage.app-path") != null ? base : base.resolve("sviluppo");
    }

    private static String percorsoDatabase() {
        String personalizzato = System.getProperty("gestoreauto.db");
        if (personalizzato != null) return personalizzato;
        try {
            Files.createDirectories(CARTELLA_DATI);
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile creare la cartella del database: " + CARTELLA_DATI, e);
        }
        return CARTELLA_DATI.resolve("gestore_auto.db").toString();
    }

    // Metodo per aprire la connessione
    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Le date sono TEXT ISO-8601; NULL o stringa vuota = nessuna data
    public static LocalDate leggiData(ResultSet rs, String colonna) throws SQLException {
        String testo = rs.getString(colonna);
        return testo == null || testo.isEmpty() ? null : LocalDate.parse(testo);
    }

    // Crea le tabelle se non esistono già
    public static void inizializzaDatabase() throws SQLException {

        // 1. Tabella Veicolo (La Targa è la Primary Key)
        String tabellaVeicoli = "CREATE TABLE IF NOT EXISTS Veicoli ("
                + "targa TEXT PRIMARY KEY, "
                + "marca_modello TEXT NOT NULL, "
                + "anno_immatricolazione INTEGER, "
                + "alimentazione TEXT, "
                + "chilometraggio INTEGER NOT NULL DEFAULT 0, "
                + "telaio_vin TEXT, "
                + "misura_pneumatici TEXT, "
                + "note TEXT" // note e promemoria della scheda Dettagli
                + ");";

        // 2. Tabella Intervento (Storico)
        String tabellaInterventi = "CREATE TABLE IF NOT EXISTS Interventi ("
                + "id_intervento INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "targa_veicolo TEXT NOT NULL, "
                + "data_intervento TEXT, " // In SQLite le date si salvano comodamente come testo (ISO-8601)
                + "km_al_momento INTEGER, "
                + "tipo_intervento TEXT, "
                + "descrizione TEXT, "
                + "costo_totale REAL, " // REAL è il formato per i numeri decimali (double)
                + "FOREIGN KEY(targa_veicolo) REFERENCES Veicoli(targa) ON DELETE CASCADE"
                + ");";

        // 3. Tabella Manutenzione Futura (Scadenze)
        String tabellaManutenzioniFuture = "CREATE TABLE IF NOT EXISTS ManutenzioniFuture ("
                + "id_manutenzione INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "targa_veicolo TEXT NOT NULL, "
                + "tipo_manutenzione TEXT, "
                + "descrizione TEXT, "
                + "costo_previsto REAL, "
                + "data_prevista TEXT, "
                + "completata INTEGER DEFAULT 0, " // SQLite non ha il Boolean. Useremo 0 per Falso, 1 per Vero
                + "FOREIGN KEY(targa_veicolo) REFERENCES Veicoli(targa) ON DELETE CASCADE"
                + ");";

        // 4. Tabella Problema (Diagnostica)
        String tabellaProblemi = "CREATE TABLE IF NOT EXISTS Problemi ("
                + "id_problema INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "targa_veicolo TEXT NOT NULL, "
                + "tipo_problema TEXT, "
                + "descrizione TEXT, "
                + "data_segnalazione TEXT, "
                + "urgenza TEXT, "
                + "stato TEXT, "
                + "codice_errore TEXT, "
                + "FOREIGN KEY(targa_veicolo) REFERENCES Veicoli(targa) ON DELETE CASCADE"
                + ");";

        // 5. Tabella Ricambio (Lista della Spesa)
        String tabellaRicambi = "CREATE TABLE IF NOT EXISTS Ricambi ("
                + "id_ricambio INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "targa_veicolo TEXT NOT NULL, "
                + "nome_ricambio TEXT NOT NULL, "
                + "codice_oem TEXT, "
                + "descrizione TEXT, "
                + "costo REAL, "
                + "link_acquisto TEXT, " // Qui salveremo i link separati da virgola
                + "comprato INTEGER DEFAULT 0, " // 0 Falso, 1 Vero
                + "FOREIGN KEY(targa_veicolo) REFERENCES Veicoli(targa) ON DELETE CASCADE"
                + ");";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(tabellaVeicoli);
            stmt.execute(tabellaInterventi);
            stmt.execute(tabellaManutenzioniFuture);
            stmt.execute(tabellaProblemi);
            stmt.execute(tabellaRicambi);

            // Migrazioni: i database creati prima di questi campi non hanno la colonna
            aggiungiColonnaSeManca(stmt, "Problemi", "codice_errore");
            aggiungiColonnaSeManca(stmt, "Veicoli", "note");
        }
    }

    // Nomi fissi scritti nel codice, mai input dell'utente: per questo concatenati nell'SQL
    private static void aggiungiColonnaSeManca(Statement stmt, String tabella, String colonna) throws SQLException {
        try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tabella + ")")) {
            while (rs.next()) if (colonna.equals(rs.getString("name"))) return;
        }
        stmt.execute("ALTER TABLE " + tabella + " ADD COLUMN " + colonna + " TEXT");
    }
}
