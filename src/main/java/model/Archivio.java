/**
 * @file Archivio.java
 * @brief Contenitore in memoria di aule, docenti e prenotazioni.
 */
package model;

import java.util.List;
import java.io.Serializable;

/**
 * @brief Archivio dell'applicazione: conserva in memoria aule, docenti e
 * prenotazioni.
 *
 * L'archivio si limita a conservare i dati e a fornirne l'accesso: i controlli
 * di validità, unicità e sovrapposizione sono svolti dai gestori del package
 * service. Il salvataggio su file è affidato a un'implementazione di
 * persistence::Persistenza.
 *
 * I getter restituiscono liste non modificabili: per aggiungere o rimuovere
 * elementi si utilizzano i metodi di aggiunta e rimozione dell'archivio. Gli
 * oggetti contenuti nelle liste rimangono modificabili, ma le modifiche ai dati
 * registrati devono essere coordinate dai gestori.
 *
 * @invariant Le liste di aule, docenti e prenotazioni non sono mai null.
 */
public class Archivio implements Serializable {

    private List<Aula> aule; ///< Aule registrate, comprese quelle eliminate conservate nello storico.
    private List<Docente> docenti; ///< Docenti registrati, compresi quelli eliminati conservati nello storico.
    private List<Prenotazione> prenotazioni;///< Tutte le prenotazioni: future, in corso e concluse.

    /**
     * @brief Crea un archivio vuoto.
     *
     * @post Le liste di aule, docenti e prenotazioni sono inizializzate e
     * vuote.
     */
    public Archivio() {
    }

    /**
     * @brief Restituisce tutte le aule presenti nell'archivio.
     *
     * @return Una lista non modificabile di tutte le aule, comprese quelle
     * eliminate. La lista è vuota se non sono presenti aule.
     */
    public List<Aula> getAule() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce tutti i docenti presenti nell'archivio.
     *
     * @return Una lista non modificabile di tutti i docenti, compresi quelli
     * eliminati. La lista è vuota se non sono presenti docenti.
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce tutte le prenotazioni presenti nell'archivio.
     *
     * @return Una lista non modificabile delle prenotazioni future, in corso e
     * concluse. La lista è vuota se non sono presenti prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Aggiunge un'aula all'archivio.
     *
     * Non verifica la validità dei dati né l'unicità del codice: questi
     * controlli sono a carico di service::GestoreAule.
     *
     * @param[in] aula L'aula da aggiungere.
     *
     * @pre aula != null
     * @pre L'oggetto aula non è già presente nell'archivio.
     *
     * @post L'aula è presente nell'archivio.
     */
    public void aggiungiAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Rimuove definitivamente un'aula dall'archivio.
     *
     * Un'aula con prenotazioni concluse non va rimossa ma marcata come
     * eliminata con Aula::setEliminata, in modo da conservarne i dati nello
     * storico.
     *
     * @param[in] aula L'aula da rimuovere.
     *
     * @pre aula != null
     * @pre L'aula è presente nell'archivio.
     * @pre Nessuna prenotazione presente nell'archivio è associata all'aula.
     *
     * @post L'aula non è più presente nell'archivio.
     */
    public void rimuoviAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Aggiunge un docente all'archivio.
     *
     * Non verifica la validità dei dati né l'unicità dell'e-mail: questi
     * controlli sono a carico di service::GestoreDocenti.
     *
     * @param[in] docente Il docente da aggiungere.
     *
     * @pre docente != null
     * @pre L'oggetto docente non è già presente nell'archivio.
     *
     * @post Il docente è presente nell'archivio.
     */
    public void aggiungiDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Rimuove definitivamente un docente dall'archivio.
     *
     * Va usato solo per i docenti senza prenotazioni associate. Un docente con
     * prenotazioni concluse non va rimosso ma marcato come eliminato con
     * Docente::setEliminato, in modo da conservarne i dati nello storico.
     *
     * @param[in] docente Il docente da rimuovere.
     *
     * @pre docente != null
     * @pre Il docente è presente nell'archivio.
     * @pre Nessuna prenotazione presente nell'archivio è associata al docente.
     *
     * @post Il docente non è più presente nell'archivio.
     */
    public void rimuoviDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Aggiunge una prenotazione all'archivio.
     *
     * Non verifica la validità dei dati né le sovrapposizioni: questi controlli
     * sono a carico di service::GestorePrenotazioni.
     *
     * @param[in] p La prenotazione da aggiungere.
     *
     * * @pre p != null
     * @pre L'oggetto p non è già presente nell'archivio.
     *
     * @post La prenotazione è presente nell'archivio.
     */
    public void aggiungiPrenotazione(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio.
     *
     * Il controllo delle condizioni che consentono la cancellazione è
     * responsabilità di service::GestorePrenotazioni.
     *
     * @param[in] p La prenotazione da rimuovere.
     *
     * @pre p != null
     * @pre La prenotazione è presente nell'archivio.
     *
     * @post La prenotazione non è più presente nell'archivio.
     */
    public void rimuoviPrenotazione(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Aggiunge in un'unica operazione più prenotazioni all'archivio.
     *
     * È usato per registrare tutte le occorrenze di una serie ricorrente e per
     * ripristinare le prenotazioni rimosse quando un salvataggio fallisce.
     *
     * @param[in] prenotazioni Le prenotazioni da aggiungere.
     *
     * @pre prenotazioni != null
     * @pre La lista non contiene elementi null né oggetti duplicati.
     * @pre Nessuna delle prenotazioni indicate è già presente nell'archivio.
     *
     * @post Tutte le prenotazioni indicate sono presenti nell'archivio.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Rimuove in un'unica operazione più prenotazioni dall'archivio.
     *
     * È usato per cancellare le occorrenze future di una serie e per annullare
     * l'inserimento di una serie quando un salvataggio fallisce.
     *
     * @param[in] prenotazioni Le prenotazioni da rimuovere.
     *
     * @pre prenotazioni != null
     * @pre La lista non contiene elementi null.
     * @pre Tutte le prenotazioni indicate sono presenti nell'archivio.
     *
     * @post Nessuna delle prenotazioni indicate è presente nell'archivio.
     */
    public void rimuoviPrenotazioni(List<Prenotazione> prenotazioni) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
