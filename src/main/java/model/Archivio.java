package model;

import java.util.List;
import java.io.Serializable;

    public class Archivio implements Serializable {
        
        private List<Aula> aule;
        private List<Docente> docenti;
        private List<Prenotazione> prenotazioni;

    public Archivio() {
    }

    public List<Aula> getAule() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void aggiungiAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void rimuoviAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void aggiungiDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void rimuoviDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void aggiungiPrenotazione(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void rimuoviPrenotazione(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void aggiungiPrenotazioni(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void rimuoviPrenotazioni(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
