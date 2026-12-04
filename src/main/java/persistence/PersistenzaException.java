/**
 * @file PersistenzaException.java
 * @brief Eccezione per gli errori di salvataggio e caricamento.
 */
package persistence;

/**
 * @brief Segnala che il salvataggio o il caricamento dell'archivio non è
 * andato a buon fine.
 *
 * Conserva l'eccezione che ha causato l'errore (per esempio una
 * java.io.IOException).
 */

public class PersistenzaException extends Exception {

    /**
        * @brief Crea l'eccezione con un messaggio e la causa dell'errore.
        *
        * @param[in] messaggio Descrizione dell'errore.
        * @param[in] causa L'eccezione che ha causato l'errore.
        */

    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
