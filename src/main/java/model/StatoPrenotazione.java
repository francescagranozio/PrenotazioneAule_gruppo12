/**
 * @file StatoPrenotazione.java
 * @brief Stati possibili di una prenotazione.
 */
package model;

/**
 * @brief Stato di una prenotazione rispetto a un istante di riferimento.
 *
 * Lo stato non viene memorizzato ma calcolato da Prenotazione::getStato.
 */
public enum StatoPrenotazione {

    /**
     * La prenotazione non è ancora iniziata.
     */
    FUTURA,
    /**
     * La prenotazione è iniziata e non è ancora terminata.
     */
    IN_CORSO,
    /**
     * La prenotazione è terminata.
     */
    CONCLUSA
}
