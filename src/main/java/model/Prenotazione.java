package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Prenotazione {

    private Aula aula;

    private Docente docente;

    private TipoAttivita tipo;

    private String denominazione;

    private LocalDate data;

    private LocalTime oraFine;

    private LocalTime oraInizio;

    private SerieRicorrente serie;

    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDate data, LocalTime oraFine, LocalTime oraInizio, SerieRicorrente serie) {
    }

    public Aula getAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Docente getDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public String getDenominazione() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public LocalDate getData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public SerieRicorrente getSerie() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setSerie(SerieRicorrente serie) {
    }

    public StatoPrenotazione getStato(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public boolean siSovrappone(LocalDateTime inizio, LocalDateTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
