package service;


import java.time.LocalDate;
import java.util.List;
import model.*;
import persistence.*;

public class GestorePrenotazioni {

    private Archivio archivio;

    private Persistenza persistenza;

    public GestorePrenotazioni(Archivio archivio, Persistenza persistenza) {
    }

    public void inserisciSingola(Prenotazione p) {
    }

    public void inserisciRicorrente(Prenotazione prima, LocalDate dataTermine)  {
    }

    public Prenotazione trovaConflitto(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void cancella(Prenotazione p)  {
    }
    
    public List<Prenotazione> getOccorrenzeFuture(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    private void verificaDatiPrenotazione(Prenotazione p)  {
    }


    public void cancellaSerieFutura(Prenotazione p) {
    }

    private List<Prenotazione> generaOccorrenze(Prenotazione prima, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private void verificaSovrapposizioni(List<Prenotazione> nuove) {
    }
}
