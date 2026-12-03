package it.ha137ck.gestoreauto.entity;

public class Veicolo {

    // attributi
    private String targa; //da usare anche come id univoco
    private String marcaModello;
    private Integer annoImmatricolazione;
    private String alimentazione;
    private int chilometraggio;
    private String telaioVIN;
    private String misuraPneumatici;

    // costruttore
    public Veicolo(String targa, String marcaModello, Integer annoImmatricolazione, String alimentazione,
                   int chilometraggio, String telaioVIN, String misuraPneumatici) {
        this.targa = targa;
        this.marcaModello = marcaModello;
        this.annoImmatricolazione = annoImmatricolazione;
        this.alimentazione = alimentazione;
        this.chilometraggio = chilometraggio;
        this.telaioVIN = telaioVIN;
        this.misuraPneumatici = misuraPneumatici;
    }


    // getter e setter
    public String getTarga() {
        return targa;
    }
    public void setTarga(String targa) {
        this.targa = targa;
    }
    public String getMarcaModello() {
        return marcaModello;
    }
    public void setMarcaModello(String marcaModello) {
        this.marcaModello = marcaModello;
    }
    public Integer getAnnoImmatricolazione() {
        return annoImmatricolazione;
    }
    public void setAnnoImmatricolazione(Integer annoImmatricolazione) {
        this.annoImmatricolazione = annoImmatricolazione;
    }
    public String getAlimentazione() {
        return alimentazione;
    }
    public void setAlimentazione(String alimentazione) {
        this.alimentazione = alimentazione;
    }
    public int getChilometraggio() {
        return chilometraggio;
    }
    public void setChilometraggio(int chilometraggio) {
        this.chilometraggio = chilometraggio;
    }
    public String getTelaioVIN() {
        return telaioVIN;
    }
    public void setTelaioVIN(String telaioVIN) {
        this.telaioVIN = telaioVIN;
    }
    public String getMisuraPneumatici() {
        return misuraPneumatici;
    }
    public void setMisuraPneumatici(String misuraPneumatici) {
        this.misuraPneumatici = misuraPneumatici;
    }

}
