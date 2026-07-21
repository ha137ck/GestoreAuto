package it.ha137ck.gestoreauto.entity;

import java.time.LocalDate;

public class ManutenzioneFutura {

    //attributi
    private int idManutenzione; //id univoco
    private String targaVeicolo;
    private String tipoManutenzione;
    private String descrizione;
    private double costoPrevisto;
    private LocalDate dataPrevista;
    private boolean completata;

    public ManutenzioneFutura(int idManutenzione, String targaVeicolo, String tipoManutenzione,
                             String descrizione, double costoPrevisto, LocalDate dataPrevista, boolean completata) {
        this.idManutenzione = idManutenzione;
        this.targaVeicolo = targaVeicolo;
        this.tipoManutenzione = tipoManutenzione;
        this.descrizione = descrizione;
        this.costoPrevisto = costoPrevisto;
        this.dataPrevista = dataPrevista;
        this.completata = completata;
    }

    // getter e setter
    public int getIdManutenzione() {
        return idManutenzione;
    }
    public void setIdManutenzione(int idManutenzione) {
        this.idManutenzione = idManutenzione;
    }
    public String getTargaVeicolo() {
        return targaVeicolo;
    }
    public void setTargaVeicolo(String targaVeicolo) {
        this.targaVeicolo = targaVeicolo;
    }
    public String getTipoManutenzione() {
        return tipoManutenzione;
    }
    public void setTipoManutenzione(String tipoManutenzione) {
        this.tipoManutenzione = tipoManutenzione;
    }
    public String getDescrizione() {
        return descrizione;
    }
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }
    public double getCostoPrevisto() {
        return costoPrevisto;
    }
    public void setCostoPrevisto(double costoPrevisto) {
        this.costoPrevisto = costoPrevisto;
    }
    public LocalDate getDataPrevista() {
        return dataPrevista;
    }
    public void setDataPrevista(LocalDate dataPrevista) {
        this.dataPrevista = dataPrevista;
    }
    public boolean isCompletata() {
        return completata;
    }
    public void setCompletata(boolean completata) {
        this.completata = completata;
    }


}
