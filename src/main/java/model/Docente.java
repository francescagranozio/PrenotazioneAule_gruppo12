package model;
import java.io.Serializable;

public class Docente implements Comparable<Docente>, Serializable{

    private String email;

    private String nome;

    private String cognome;

    private boolean eliminato;

    public Docente(String email, String nome, String cognome) {
    }

    public String getEmail() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setEmail(String email) {
    }

    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setNome(String nome) {
    }

    public String getCognome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setCognome(String cognome) {
    }

    public boolean isEliminato() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setEliminato(boolean eliminato) {
    }
    private void verificaDatiDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    

    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
