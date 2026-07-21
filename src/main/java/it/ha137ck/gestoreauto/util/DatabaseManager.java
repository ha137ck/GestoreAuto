package it.ha137ck.gestoreauto.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager { //TODO DatabaseManager.inizializzaDatabase(); da mettere nel main.

    // Il nome del file del database portatile
    private static final String URL = "jdbc:sqlite:gestore_auto.db";

    // Metodo per aprire la connessione
    public static Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println("Errore di connessione a SQLite: " + e.getMessage());
        }
        return conn;
    }

    // Metodo che crea le tabelle se non esistono già
    public static void inizializzaDatabase() {

        // 1. Tabella Veicolo (La Targa è la Primary Key)
        String tabellaVeicoli = "CREATE TABLE IF NOT EXISTS Veicoli ("
                + "targa TEXT PRIMARY KEY, "
                + "marca_modello TEXT NOT NULL, "
                + "anno_immatricolazione INTEGER, "
                + "alimentazione TEXT, "
                + "chilometraggio INTEGER NOT NULL DEFAULT 0, "
                + "telaio_vin TEXT, "
                + "misura_pneumatici TEXT"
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

            // Abilita il vincolo delle Foreign Keys (fondamentale per ON DELETE CASCADE in SQLite)
            stmt.execute("PRAGMA foreign_keys = ON;");

            // Creazione effettiva delle tabelle
            stmt.execute(tabellaVeicoli);
            stmt.execute(tabellaInterventi);
            stmt.execute(tabellaManutenzioniFuture);
            stmt.execute(tabellaProblemi);
            stmt.execute(tabellaRicambi);

            System.out.println("Database inizializzato con successo! Tabelle pronte.");

        } catch (SQLException e) {
            System.out.println("Errore durante la creazione delle tabelle: " + e.getMessage());
        }
    }
}
