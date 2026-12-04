package it.ha137ck.gestoreauto.entity;

import java.time.LocalDate;

public class Problema {

    //attributi
    private int idProblema; //id univoco
    private String targaVeicolo;
    private String tipoProblema;
    private String descrizione;
    private LocalDate dataSegnalazione;
    private String urgenza;
    private String stato;
    private String codiceErrore; // facoltativo

    public Problema(int idProblema, String targaVeicolo, String tipoProblema, String descrizione,
                    LocalDate dataSegnalazione, String urgenza, String stato, String codiceErrore) {
        this(idProblema, targaVeicolo, tipoProblema, descrizione, dataSegnalazione, urgenza, stato);
        this.codiceErrore = codiceErrore;
    }

    public Problema(int idProblema, String targaVeicolo, String tipoProblema, String descrizione,
                    LocalDate dataSegnalazione, String urgenza, String stato) {
        this.idProblema = idProblema;
        this.targaVeicolo = targaVeicolo;
        this.tipoProblema = tipoProblema;
        this.descrizione = descrizione;
        this.dataSegnalazione = dataSegnalazione;
        this.urgenza = urgenza;
        this.stato = stato;
    }

    // getter e setter
    public int getIdProblema() {
        return idProblema;
    }
    public void setIdProblema(int idProblema) {
        this.idProblema = idProblema;
    }
    public String getTargaVeicolo() {
        return targaVeicolo;
    }
    public void setTargaVeicolo(String targaVeicolo) {
        this.targaVeicolo = targaVeicolo;
    }
    public String getTipoProblema() {
        return tipoProblema;
    }
    public void setTipoProblema(String tipoProblema) {
        this.tipoProblema = tipoProblema;
    }
    public String getDescrizione() {
        return descrizione;
    }
    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }
    public LocalDate getDataSegnalazione() {
        return dataSegnalazione;
    }
    public void setDataSegnalazione(LocalDate dataSegnalazione) {
        this.dataSegnalazione = dataSegnalazione;
    }
    public String getUrgenza() {
        return urgenza;
    }
    public void setUrgenza(String urgenza) {
        this.urgenza = urgenza;
    }
    public String getStato() {
        return stato;
    }
    public void setStato(String stato) {
        this.stato = stato;
    }
    public String getCodiceErrore() {
        return codiceErrore;
    }
    public void setCodiceErrore(String codiceErrore) {
        this.codiceErrore = codiceErrore;
    }


}
