package service;

import java.util.List;
import model.Prenotazione;

public class OperazioneNonConsentitaException {

    private List<Prenotazione> prenotazioniCoinvolte;

    public OperazioneNonConsentitaException(String messaggio) {
    }

    public OperazioneNonConsentitaException(String messaggio, List<Prenotazione> prenotazioniCoinvolte) {
    }

    public List<Prenotazione> getPrenotazioniCoinvolte() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
