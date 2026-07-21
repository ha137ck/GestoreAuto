package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import java.util.List;

public interface ManutenzioneFuturaDAO {

    void inserisciManutenzione(ManutenzioneFutura m);
    List<ManutenzioneFutura> getManutenzioniPerTarga(String targa);
    void aggiornaManutenzione(ManutenzioneFutura m);
    void eliminaManutenzione(int idManutenzione);

}