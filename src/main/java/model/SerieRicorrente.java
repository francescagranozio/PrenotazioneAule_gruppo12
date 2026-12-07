/**
 * @file SerieRicorrente.java
 * @brief Classe che rappresenta una serie di prenotazioni settimanali.
 */
package model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @brief Serie di prenotazioni con ricorrenza settimanale.
 *
 * Tutte le occorrenze della stessa serie fanno riferimento allo stesso oggetto
 * SerieRicorrente: è così che si riconosce l'appartenenza di una prenotazione a
 * una serie.
 *
 * La data di termine è inclusiva e si riferisce alla data di inizio delle
 * occorrenze.
 */
public class SerieRicorrente implements Serializable {

    private LocalDate dataTermine;

    /**
     * @brief Crea una serie ricorrente.
     *
     * @param[in] dataTermine Data di termine della ricorrenza, inclusa.
     *
     * @pre dataTermine != null
     *
     * @post getDataTermine() == dataTermine
     */
    public SerieRicorrente(LocalDate dataTermine) {
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza.
     *
     * @return La data di termine della ricorrenza, inclusa, entro la quale
     * possono iniziare le occorrenze settimanali della serie.
     */
    public LocalDate getDataTermine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
