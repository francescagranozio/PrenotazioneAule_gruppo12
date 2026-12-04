package service;

import java.util.List;
import model.Prenotazione;

public class OperazioneNonConsentitaException extends Exception{

    private List<Prenotazione> prenotazioniCoinvolte;

    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }

    public OperazioneNonConsentitaException(String messaggio, List<Prenotazione> prenotazioniCoinvolte) {
        super(messaggio);
    }

    public List<Prenotazione> getPrenotazioniCoinvolte() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
