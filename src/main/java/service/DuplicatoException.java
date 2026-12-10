/**
 * @file DuplicatoException.java
 * @brief Eccezione per la violazione di un vincolo di unicità.
 */
package service;

/**
 * @brief Segnala che un identificativo è già usato nell'archivio.
 *
 * È lanciata quando il codice di un'aula o l'indirizzo e-mail di un docente è
 * già assegnato a un'altra aula o a un altro docente, compresi quelli eliminati
 * e conservati nello storico.
 */
public class DuplicatoException extends Exception {
    
    private static final long serialVersionUID = 1L;
    /**
     * @brief Crea l'eccezione con un messaggio.
     *
     * @param[in] messaggio Descrizione dell'identificativo duplicato.
     */
    public DuplicatoException(String messaggio) {
        super(messaggio);
    }
}
