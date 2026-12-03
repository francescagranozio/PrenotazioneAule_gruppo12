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

    public Aula filtraPerAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Docente filtraPerDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public int cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMinima) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Aula getPrenotazioniNonConcluse(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Docente getPrenotazioniNonConcluse(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public LocalTime cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> getAulePerFiltro() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Docente> getDocentiPerFiltro() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
