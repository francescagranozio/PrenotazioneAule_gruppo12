/**
 * @file OperazioneNonConsentitaException.java
 * @brief Eccezione per le operazioni che le regole del sistema non consentono.
 */

package service;

import java.util.List;
import model.Prenotazione;


/**
 * @brief Segnala che un'operazione non può essere eseguita nello stato
 * attuale dell'archivio.
 *
 * Viene lanciata ad esempio quando si tenta di eliminare un'aula o un docente
 * con prenotazioni future o in corso, di cancellare una prenotazione già
 * iniziata o di registrare una prenotazione che inizia nel passato. Quando
 * l'operazione è bloccata da alcune prenotazioni, l'eccezione le riporta
 * affinchè l'interfaccia possa mostrarle all'utente.
 */
public class OperazioneNonConsentitaException extends Exception{

    private List<Prenotazione> prenotazioniCoinvolte;   ///< Prenotazioni che impediscono l'operazione.
    
    /**
     * @brief Crea l'eccezione con un messaggio.
     *
     * @param[in] messaggio Motivo per cui l'operazione non è consentita.
     *
     * @post getPrenotazioniCoinvolte() restituisce una lista vuota.
     */
    
    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }
    
    /**
     * @brief Crea l'eccezione per un'operazione non consentita che non
     * dipende da altre prenotazioni.
     *
     * Si usa per esempio quando si tenta di cancellare una prenotazione già
     * iniziata o di registrarne una che inizia nel passato.
     *
     * @param[in] messaggio Motivo per cui l'operazione non è consentita,
     * mostrato all'utente.
     *
     * @pre messaggio != null
     * @post getMessage() restituisce messaggio.
     * @post getPrenotazioniCoinvolte() restituisce una lista vuota.
     */

    public OperazioneNonConsentitaException(String messaggio, List<Prenotazione> prenotazioniCoinvolte) {
        super(messaggio);
    }
    
    
    
    /**
     * @brief Restituisce le prenotazioni che impediscono l'operazione.
     *
     * @return Una lista non modificabile delle prenotazioni coinvolte,
     * eventualmente vuota.
     */

    public List<Prenotazione> getPrenotazioniCoinvolte() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
