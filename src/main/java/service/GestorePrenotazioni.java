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

    public Prenotazione inserisciSingola(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public LocalDate inserisciRicorrente(Prenotazione p, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Prenotazione trovaConflitto(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Prenotazione cancella(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Prenotazione cancellaSerieFutura(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private List<Prenotazione> generaOccorrenza(Prenotazione prima, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private void verificaSovrapposizioni(List<Prenotazione> nuove) {
    }
}
