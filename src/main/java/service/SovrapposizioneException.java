/**
 * @file SovrapposizioneException.java
 * @brief Eccezione per le prenotazioni in conflitto.
 */
package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Prenotazione;

/**
 * @brief Segnala che una o più prenotazioni da registrare si sovrappongono a
 * prenotazioni già presenti.
 *
 * I conflitti sono separati tra quelli relativi all'aula e quelli relativi al
 * docente, così l'interfaccia può indicare all'utente se il conflitto riguarda
 * l'aula, il docente o entrambi.Una prenotazione esistente della stessa aula e
 * dello stesso docente compare in entrambe le liste.
 *
 * @invariant conflittiAula != null
 * @invariant conflittiDocente != null
 */
public class SovrapposizioneException extends Exception {

    private static final long serialVersionUID = 1L;    

    private final List<Prenotazione> conflittiAula;

    private final List<Prenotazione> conflittiDocente;

    /**
     * @brief Crea l'eccezione con il messaggio e le prenotazioni in conflitto.
     *
     * @param[in] messaggio Descrizione del conflitto.
     * @param[in] conflittiAula Prenotazioni esistenti nella stessa aula che si
     * sovrappongono.
     * @param[in] conflittiDocente Prenotazioni esistenti dello stesso docente
     * che si sovrappongono.
     *
     * @pre conflittiAula != null, conflittiDocente != null e almeno una delle
     * due liste non è vuota
     */
    public SovrapposizioneException(String messaggio, List<Prenotazione> conflittiAula, List<Prenotazione> conflittiDocente) {
        super(messaggio);
        this.conflittiAula = Collections.unmodifiableList(new ArrayList<>(conflittiAula));
        this.conflittiDocente = Collections.unmodifiableList(new ArrayList<>(conflittiDocente));
    }

    /**
     * @brief Restituisce le prenotazioni in conflitto per l'aula.
     *
     * @return Una lista non modificabile, eventualmente vuota.
     */
    public List<Prenotazione> getConflittiAula() {
        return conflittiAula;
    }

    /**
     * @brief Restituisce le prenotazioni in conflitto per il docente.
     *
     * @return Una lista non modificabile, eventualmente vuota.
     */
    public List<Prenotazione> getConflittiDocente() {
        return conflittiDocente;
    }
}
