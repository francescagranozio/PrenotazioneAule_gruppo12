package model;

import java.io.Serializable;
import java.time.LocalDate;

public class SerieRicorrente implements Serializable{

    private LocalDate dataTermine;

    public SerieRicorrente(LocalDate dataTermine) {
    }

    public LocalDate getDataTermine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
