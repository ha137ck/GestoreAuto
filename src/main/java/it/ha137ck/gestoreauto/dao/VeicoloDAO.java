package it.ha137ck.gestoreauto.dao;

import java.sql.SQLException;
import it.ha137ck.gestoreauto.entity.Veicolo;
import java.util.List;

public interface VeicoloDAO {

    void inserisciVeicolo(Veicolo veicolo) throws SQLException;
    List<Veicolo> getTuttiVeicoli() throws SQLException;
    Veicolo getVeicoloPerTarga(String targa) throws SQLException;
    void aggiornaVeicolo(Veicolo veicolo) throws SQLException;
    void eliminaVeicolo(String targa) throws SQLException;
    // note e promemoria del veicolo (null se mai scritte); non fanno parte di Veicolo, si leggono solo nel dettaglio
    String getNote(String targa) throws SQLException;
    void salvaNote(String targa, String note) throws SQLException;

}
