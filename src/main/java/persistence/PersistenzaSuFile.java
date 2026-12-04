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
 * scrive prima su un file temporaneo e sostituisce il file dell'archivio solo
 * se la scrittura è riuscita.
 */

public class PersistenzaSuFile implements Persistenza {

    private String percorsoFile;  ///< Percorso del file dell'archivio.

    /**
         * @brief Crea una persistenza che usa il file indicato.
         *
         * @param[in] percorsoFile Percorso del file dell'archivio.
         *
         * @pre percorsoFile != null e non vuoto
         */

    public PersistenzaSuFile(String percorsoFile) {
    }

    /**
        * @brief Salva l'archivio nel file.
        *
        * @param[in] archivio L'archivio da salvare.
        *
        * @throws PersistenzaException Se il file non può essere scritto.
        *
        * @pre archivio != null
        * @post Se il metodo termina normalmente, il file contiene l'archivio. Se
        * lancia un'eccezione, il file conserva l'ultima versione salvata
        * correttamente.
        */

    @Override
    public void salva(Archivio archivio) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Carica l'archivio dal file.
     *
     * @return L'archivio letto dal file, oppure un archivio vuoto se il file
     * non esiste.
     *
     * @throws PersistenzaException Se il file esiste ma non può essere letto o
     * non contiene un archivio valido.
     */

    @Override
    public Archivio carica() throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
