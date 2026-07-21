package it.ha137ck.gestoreauto.entity;

import java.util.List;

public class Ricambio {

    //attributi
    private int idRicambio; //id univoco
    private String targaVeicolo;
    private String nomeRicambio;
    private String codiceOEM;
    private String descrizione;
    private double costo;
    private List<String> linkAcquisto;
    private boolean comprato;

    public Ricambio(int idRicambio, String targaVeicolo, String nomeRicambio, String codiceOEM,
                    String descrizione, double costo, List<String> linkAcquisto, boolean comprato) {
        this.idRicambio = idRicambio;
        this.targaVeicolo = targaVeicolo;
        this.nomeRicambio = nomeRicambio;
        this.codiceOEM = codiceOEM;
        this.descrizione = descrizione;
        this.costo = costo;
        this.linkAcquisto = linkAcquisto;
        this.comprato = comprato;
    }

    // getter e setter
    public int getIdRicambio() {
        return idRicambio;
    }
    public void setIdRicambio(int idRicambio) {
        this.idRicambio = idRicambio;
    }
    public String getTargaVeicolo() {
        return targaVeicolo;
    }
    public void setTargaVeicolo(String targaVeicolo) {
        this.targaVeicolo = targaVeicolo;
    }
    public String getNomeRicambio() {
        return nomeRicambio;
    }
    public void setNomeRicambio(String nomeRicambio) {
        this.nomeRicambio = nomeRicambio;
    }
    public String getCodiceOEM() {
        return codiceOEM;
    }
    public void setCodiceOEM(String codiceOEM) {
        this.codiceOEM = codiceOEM;
    }
    public String getDescrizione() {
        return descrizione;
    }
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }
    public double getCosto() {
        return costo;
    }
    public void setCosto(double costo) {
        this.costo = costo;
    }
    public List<String> getLinkAcquisto() {
        return linkAcquisto;
    }
    public void setLinkAcquisto(List<String> linkAcquisto) {
        this.linkAcquisto = linkAcquisto;
    }
    public boolean isComprato() {
        return comprato;
    }
    public void setComprato(boolean comprato) {
        this.comprato = comprato;
    }


}
