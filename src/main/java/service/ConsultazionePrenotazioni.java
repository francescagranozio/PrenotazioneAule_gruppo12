package service;

import java.time.*;
import java.util.*;
import model.*;

public class ConsultazionePrenotazioni {

    private Archivio archivio;

    public ConsultazionePrenotazioni(Archivio archivio) {
    }

    public List<Prenotazione> getPrenotazioniOrdinate() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Prenotazione> filtraPerAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Prenotazione> filtraPerDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMinima) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public  List<Prenotazione> getPrenotazioniNonConcluse(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public  List<Prenotazione> getPrenotazioniNonConcluse(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> getAulePerFiltro() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Docente> getDocentiPerFiltro() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
