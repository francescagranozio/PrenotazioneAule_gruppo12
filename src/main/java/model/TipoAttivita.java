/**
 * @file TipoAttivita.java
 * @brief Tipi di attività per cui si può prenotare un'aula.
 */
package model;

/**
 * @brief Tipo dell'attività svolta durante una prenotazione.
 */
public enum TipoAttivita {

    /**
     * Lezione di un corso.
     */
    LEZIONE,
    /**
     * Prova d'esame.
     */
    ESAME,
    /**
     * Seminario.
     */
    SEMINARIO,
    /**
     * Attività non riconducibile alle altre tipologie previste.
     */
    ALTRO
}
