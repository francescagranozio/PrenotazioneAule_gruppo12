/**
 * @file PersistenzaException.java
 * @brief Eccezione per gli errori di salvataggio e caricamento.
 */
package persistence;

/**
 * @brief Segnala che il salvataggio o il caricamento dell'archivio non è andato
 * a buon fine.
 *
 * Conserva la causa originale dell'errore per consentire di individuare il
 * problema che ha impedito il completamento dell'operazione.
 */
public class PersistenzaException extends Exception {

    /**
     * @brief Crea l'eccezione con un messaggio e la causa dell'errore.
     *
     * @param[in] messaggio Descrizione dell'errore.
     * @param[in] causa La causa originale dell'errore, oppure null se non è
     * disponibile.
     */
    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
