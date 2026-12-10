/**
 * @file DatiNonValidiException.java
 * @brief Eccezione per i dati che non rispettano i vincoli di validità.
 */
package service;

/**
 * @brief Segnala che i dati inseriti dall'utente non sono validi.
 *
 * È lanciata, per esempio, quando un campo obbligatorio è vuoto, un valore
 * numerico è fuori dall'intervallo ammesso o un intervallo temporale non è
 * valido. Il messaggio descrive il dato errato e viene mostrato all'utente.
 */
public class DatiNonValidiException extends Exception {
    
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con un messaggio descrittivo.
     *
     * @param[in] messaggio Descrizione del dato non valido.
     */
    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}
