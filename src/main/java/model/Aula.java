package model;

public class Aula {

    private String codice;

    private String nome;

    private String edificio;

    private int piano;

    private int capienza;

    private boolean eliminata;

    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
    }

    public String getCodice() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setCodice(String codice) {
    }

    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setNome(String nome) {
    }

    public int getPiano() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setPiano(int piano) {
    }

    public int getCapienza() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setCapienza(int capienza) {
    }

    public boolean isEliminata() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public String getEdificio() {
        return edificio;
    }

    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }
    
    
    public void setEliminata(boolean eliminata) {
    }
}
