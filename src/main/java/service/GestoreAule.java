package service;

import java.util.List;
import model.*;
import persistence.*;

public class GestoreAule {

    private Archivio archivio;

    private Persistenza persistenza;

    private ConsultazionePrenotazioni consultazione;

    public GestoreAule(Archivio archivio, Persistenza persistenza, ConsultazionePrenotazioni consultazione) {
    }

    public void aggiungi(Aula aula) {
    }

    public void modifica(Aula aula, Aula nuoviDati) {
    }

    public void elimina(Aula aula) {
    }

    public List<Aula> getAule() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> cercaPerNome(String nome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Aula> cercaPerCapienzaMinima(int capienzaMinima) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Aula cercaPerCodice(String codice) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private void verificaUnicitaCodice(String codice, Aula esclusa) {
    }
    private void verificaDatiAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
