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
 * Per questo la classe non ridefinisce equals() e hashCode(): l'uguaglianza
 * ereditata da Object, basata sul riferimento, è proprio quella richiesta. Due
 * serie distinte con la stessa data di termine sono serie diverse.
 *
 * La data di termine è inclusiva e si riferisce alla data di inizio delle
 * occorrenze.
 */
public class SerieRicorrente implements Serializable {

    private static final long serialVersionUID = 1L;

    private final LocalDate dataTermine;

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
        this.dataTermine = dataTermine;
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza.
     *
     * @return La data di termine della ricorrenza, inclusa, entro la quale
     * possono iniziare le occorrenze settimanali della serie.
     */
    public LocalDate getDataTermine() {
        return dataTermine;
    }

    /**
         * @brief Restituisce una descrizione testuale della serie.
         *
         * @return La ricorrenza e la data di termine della serie.
         */
        @Override
        public String toString() {
            return "Serie settimanale fino al " + dataTermine;
        }
}
