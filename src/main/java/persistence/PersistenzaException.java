/**
 * @file PersistenzaException.java
 * @brief Eccezione per gli errori di salvataggio e caricamento.
 */
package persistence;

/**
 * @brief Segnala che il salvataggio o il caricamento dell'archivio non è andato
 * a buon fine.
 *
 * È un'eccezione controllata: chi invoca i metodi di Persistenza è obbligato a gestirla oppure a rilanciarla.
 *
 * Offre un costruttore senza parametri e uno con il messaggio. Il terzo costruttore conserva anche la
 * causa originale dell'errore, ad esempio l'IOException che ha impedito il
 * completamento dell'operazione.
 */
public class PersistenzaException extends Exception {

    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Crea l'eccezione senza messaggio.
     */
    public PersistenzaException() {
        super();
    }

    /**
     * @brief Crea l'eccezione con un messaggio.
     *
     * @param[in] messaggio Descrizione dell'errore.
     */
    public PersistenzaException(String messaggio) {
        super(messaggio);
    }
    /** 
     * @brief Crea l'eccezione con un messaggio e la causa dell'errore.
     *
     * @param[in] messaggio Descrizione dell'errore.
     * @param[in] causa La causa originale dell'errore.
     */
    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
