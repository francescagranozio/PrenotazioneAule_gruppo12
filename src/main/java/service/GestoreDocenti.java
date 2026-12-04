package service;

import java.util.*;
import model.*;
import persistence.*;

public class GestoreDocenti {

    private Archivio archivio;

    private Persistenza persistenza;

    private ConsultazionePrenotazioni consultazione;

    public GestoreDocenti(Archivio archivio, Persistenza persistenza, ConsultazionePrenotazioni consultazione) {
    }

    public void modifica(Docente docente, Docente nuoviDati) {
    }

    public void elimina(Docente docente) {
    }

    public List<Docente> getDocentiOrdinati() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Docente> cercaPerCognome(String cognome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Docente cercaPerEmail(String email) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    private void verificaUnicitaEmail(String email, Docente escluso) {
    }
    private void verificaDatiDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    public void aggiungi(Docente docente) {
    }
}
