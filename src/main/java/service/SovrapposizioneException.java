package service;


import java.util.List;
import model.Prenotazione;

public class SovrapposizioneException extends Exception{

    private List<Prenotazione> conflittiAula;

    private List<Prenotazione> conflittiDocente;

    public SovrapposizioneException(String messaggio, List<Prenotazione> conflittiAula, List<Prenotazione> conflittiDocente) {
        super(messaggio);
    }

    public List<Prenotazione> getConflittiAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Prenotazione> getConflittiDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
