package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Prenotazione implements Serializable {

    private Aula aula;

    private Docente docente;

    private TipoAttivita tipo;

    private String denominazione;

    private LocalDateTime inizio;

    private LocalDateTime fine;

    private SerieRicorrente serie;

    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDateTime inizio, LocalDateTime fine) {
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

    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    public LocalDateTime getFine() {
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
