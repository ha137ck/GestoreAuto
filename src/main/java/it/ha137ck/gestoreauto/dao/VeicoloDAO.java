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

}
