package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.entity.Ricambio;
import java.util.List;

public interface RicambioDAO {

    void inserisciRicambio(Ricambio r);
    List<Ricambio> getRicambiPerTarga(String targa);
    void aggiornaRicambio(Ricambio r);
    void eliminaRicambio(int idRicambio);

}