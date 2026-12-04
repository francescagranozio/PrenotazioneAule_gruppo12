/**
 * @file Persistenza.java
 * @brief Interfaccia per il salvataggio e il caricamento dell'archivio.
 */

package persistence;
import model.Archivio;

/**
 * @brief Astrazione del meccanismo di salvataggio e caricamento
 * dell'archivio.
 *
 * I gestori del package service dipendono da questa interfaccia e non da
 * un'implementazione concreta: il formato e il supporto di memorizzazione
 * possono cambiare senza modificare i gestori.
 */


public interface Persistenza {
    
    /**
     * @brief Salva l'intero contenuto dell'archivio.
     *
     * @param[in] archivio L'archivio da salvare.
     *
     * @throws PersistenzaException Se il salvataggio non va a buon fine.
     * In questo caso, l'ultima versione salvata correttamente, se presente,
     * rimane invariata.
     *
     * @pre archivio != null
     *
     * @post Se il metodo termina normalmente, i dati salvati corrispondono
     * al contenuto dell'archivio.
     */


    public void salva(Archivio archivio) throws PersistenzaException;

    /**
     * @brief Carica l'archivio salvato in precedenza.
     *
     * @return L'archivio precedentemente salvato, oppure un archivio vuoto
     * se non esiste alcun salvataggio precedente.
     *
     * @throws PersistenzaException Se i dati salvati esistono ma non possono
     * essere letti oppure non rappresentano un archivio valido.
     *
     * @post I dati memorizzati non vengono modificati, anche in caso
     * di errore durante il caricamento.
     */


    public Archivio carica() throws PersistenzaException;
}
