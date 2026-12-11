/**
 * @file OperazioneNonConsentitaException.java
 * @brief Eccezione per le operazioni che le regole del sistema non consentono.
 */
package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Prenotazione;

/**
 * @brief Segnala che un'operazione non può essere eseguita nello stato attuale
 * dell'archivio.
 *
 * Viene lanciata ad esempio quando si tenta di eliminare un'aula o un docente
 * con prenotazioni future o in corso, di cancellare una prenotazione già
 * iniziata o di registrare una prenotazione che inizia nel passato. Quando
 * l'operazione è bloccata da alcune prenotazioni, l'eccezione le riporta
 * affinchè l'interfaccia possa mostrarle all'utente.
 *
 * @invariant prenotazioniCoinvolte != null
 */
public class OperazioneNonConsentitaException extends Exception {

    private static final long serialVersionUID = 1L;
    private final List<Prenotazione> prenotazioniCoinvolte;

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo. Si utilizza quando
     * l'operazione non consentita non dipende dalla presenza di altre
     * prenotazioni, ad esempio quando si tenta di cancellare una prenotazione
     * già iniziata o di registrarne una che inizia nel passato.
     *
     * @param[in] messaggio Motivo per cui l'operazione non è consentita.
     *
     * @post getMessage() restituisce messaggio.
     * @post getPrenotazioniCoinvolte() restituisce una lista vuota.
     */
    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
        this.prenotazioniCoinvolte = Collections.emptyList();
    }

    /**
     * @brief Crea l'eccezione con l'elenco delle prenotazioni che impediscono
     * l'operazione.
     *
     * @param[in] messaggio Motivo per cui l'operazione non è consentita.
     * @param[in] prenotazioniCoinvolte Elenco delle prenotazioni che
     * impediscono l'operazione.
     *
     * @pre prenotazioniCoinvolte != null
     * @post getMessage() restituisce messaggio.
     * @post getPrenotazioniCoinvolte() restituisce una lista non modificabile
     * contenente le prenotazioni ricevute, nello stesso ordine.
     */
    public OperazioneNonConsentitaException(String messaggio, List<Prenotazione> prenotazioniCoinvolte) {
        super(messaggio);
        this.prenotazioniCoinvolte = Collections.unmodifiableList(new ArrayList<>(prenotazioniCoinvolte));
    }

    /**
     * @brief Restituisce le prenotazioni che impediscono l'operazione.
     *
     * @return Una lista non modificabile delle prenotazioni coinvolte,
     * eventualmente vuota.
     */
    public List<Prenotazione> getPrenotazioniCoinvolte() {
        return prenotazioniCoinvolte;
    }
}
