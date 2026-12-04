/**
 * @file PersistenzaSuFile.java
 * @brief Implementazione della persistenza su file.
 */

package persistence;

import model.Archivio;


/**
 * @brief Salva e carica l'archivio da un file.
 *
 * Per rispettare il requisito di integrità dell'archivio, il salvataggio
 * scrive prima su un file temporaneo. Il file dell'archivio viene
 * sostituito soltanto dopo il completamento corretto della scrittura.
 *
 * La strategia di sostituzione deve garantire la conservazione
 * dell'ultima versione salvata correttamente in caso di errore.
 */


public class PersistenzaSuFile implements Persistenza {

    private String percorsoFile;  ///< Percorso del file dell'archivio.

   /**
     * @brief Crea una persistenza che usa il file indicato.
     *
     * @param[in] percorsoFile Percorso del file dell'archivio.
     *
     * @pre percorsoFile != null
     * @pre percorsoFile non è vuoto e non contiene soltanto spazi.
     *
     * @post La persistenza utilizza il percorso ricevuto per le successive
     * operazioni di salvataggio e caricamento.
     */


    public PersistenzaSuFile(String percorsoFile) {
    }

     /**
     * @brief Salva l'archivio nel file.
     *
     * @param[in] archivio L'archivio da salvare.
     *
     * @throws PersistenzaException Se il salvataggio non va a buon fine,
     * anche durante la sostituzione del file dell'archivio.
     * In questo caso, l'ultima versione salvata correttamente, se presente,
     * rimane invariata.
     *
     * @pre archivio != null
     *
     * @post Se il metodo termina normalmente, il file contiene i dati
     * dell'archivio ricevuto.
     */


    @Override
    public void salva(Archivio archivio) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

     /**
     * @brief Carica l'archivio dal file.
     *
     * @return L'archivio letto dal file, oppure un archivio vuoto
     * se il file non esiste.
     *
     * @throws PersistenzaException Se il file esiste ma non può essere
     * letto oppure non contiene un archivio valido.
     *
     * @post Il file dell'archivio non viene modificato, anche in caso
     * di errore durante il caricamento.
     */


    @Override
    public Archivio carica() throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
