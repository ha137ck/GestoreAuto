package it.ha137ck.gestoreauto.entity;

import java.time.LocalDate;

public class Intervento {

    //attributi
    private int idIntervento; //id univoco
    private String targaVeicolo;
    private LocalDate dataIntervento;
    private int kmAlMomento;
    private String tipoIntervento;
    private String descrizione;
    private double costoTotale;

    public Intervento(int idIntervento, String targaVeicolo, LocalDate dataIntervento, int kmAlMomento,
                      String tipoIntervento, String descrizione, double costoTotale) {
        this.idIntervento = idIntervento;
        this.targaVeicolo = targaVeicolo;
        this.dataIntervento = dataIntervento;
        this.kmAlMomento = kmAlMomento;
        this.tipoIntervento = tipoIntervento;
        this.descrizione = descrizione;
        this.costoTotale = costoTotale;
    }

    // getter e setter
    public int getIdIntervento() {
        return idIntervento;
    }
    public void setIdIntervento(int idIntervento) {
        this.idIntervento = idIntervento;
    }
    public String getTargaVeicolo() {
        return targaVeicolo;
    }
    public void setTargaVeicolo(String targaVeicolo) {
        this.targaVeicolo = targaVeicolo;
    }
    public LocalDate getDataIntervento() {
        return dataIntervento;
    }
    public void setDataIntervento(LocalDate dataIntervento) {
        this.dataIntervento = dataIntervento;
    }
    public int getKmAlMomento() {
        return kmAlMomento;
    }
    public void setKmAlMomento(int kmAlMomento) {
        this.kmAlMomento = kmAlMomento;
    }
    public String getTipoIntervento() {
        return tipoIntervento;
    }
    public void setTipoIntervento(String tipoIntervento) {
        this.tipoIntervento = tipoIntervento;
    }
    public String getDescrizione() {
        return descrizione;
    }
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }
    public double getCostoTotale() {
        return costoTotale;
    }
    public void setCostoTotale(double costoTotale) {
        this.costoTotale = costoTotale;
    }


}
