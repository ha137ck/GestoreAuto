package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.entity.Veicolo;
import java.util.List;

public interface VeicoloDAO {

    void inserisciVeicolo(Veicolo veicolo);
    List<Veicolo> getTuttiVeicoli();
    Veicolo getVeicoloPerTarga(String targa);
    void aggiornaVeicolo(Veicolo veicolo);
    void eliminaVeicolo(String targa);

}
