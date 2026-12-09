/**
 * @file Archivio.java
 * @brief Contenitore in memoria di aule, docenti e prenotazioni.
 */
package model;

import java.util.List;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;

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
 * elementi si utilizzano i metodi di aggiungi e rimuovi. Gli oggetti contenuti
 * nelle liste possono essere modificabili. Le modifiche agli oggetti registrati
 * devono essere coordinate dai gestori del package service.
 * 
 * I metodi di rimozione cercano l'elemento con equals(), come remove() e
 * removeAll() delle collezioni: un'aula è individuata dal codice, un docente
 * dall'e-mail, una prenotazione da aula e inizio. Questo è corretto perché il
 * package service garantisce che questi attributi siano univoci.
 *
 * Le liste sono dichiarate final: il riferimento a ciascuna lista non cambia
 * mai, cambia solo il suo contenuto.
 *
 * @invariant Le liste di aule, docenti e prenotazioni non sono mai null.
 */
public class Archivio implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private final List<Aula> aule;
    private final List<Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Crea un archivio vuoto.
     *
     * @post Le liste di aule, docenti e prenotazioni sono inizializzate e
     * vuote.
     */
    public Archivio() {
        aule = new ArrayList<>();
        docenti = new ArrayList<>();
        prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce tutte le aule presenti nell'archivio.
     *
     * @return Una lista non modificabile delle aule registrate, comprese quelle
     * eliminate conservate nello storico. La lista è vuota se non sono presenti
     * aule.
     *
     */
    public List<Aula> getAule() {
        return Collections.unmodifiableList(aule);
    }

    /**
     * @brief Restituisce tutti i docenti presenti nell'archivio.
     *
     * @return Una lista non modificabile dei docenti registrati, compresi
     * quelli eliminati conservati nello storico. La lista è vuota se non sono
     * presenti docenti.
     */
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(docenti);
    }

    /**
     * @brief Restituisce tutte le prenotazioni presenti nell'archivio.
     *
     * @return Una lista non modificabile delle prenotazioni future, in corso e
     * concluse. La lista è vuota se non sono presenti prenotazioni.
     */
    public List<Prenotazione> getPrenotazioni() {
        return Collections.unmodifiableList(prenotazioni);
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
        aule.add(aula);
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
     * @pre All'aula non è associata alcuna prenotazione.
     *
     * @post L'aula non è più presente nell'archivio.
     */
    public void rimuoviAula(Aula aula) {
        aule.remove(aula);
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
        docenti.add(docente);
    }

    /**
     * @brief Rimuove definitivamente un docente dall'archivio.
     *
     * Un docente con prenotazioni concluse non deve essere rimosso, ma marcato
     * come eliminato mediante Docente::setEliminato.
     *
     * @param[in] docente Il docente da rimuovere.
     *
     * @pre docente != null
     * @pre Il docente è presente nell'archivio.
     * @pre Al docente non è associata alcuna prenotazione.
     *
     * @post Il docente non è più presente nell'archivio.
     */
    public void rimuoviDocente(Docente docente) {
        docenti.remove(docente);
    }

    /**
     * @brief Aggiunge una prenotazione all'archivio.
     *
     * Non verifica la validità dei dati né le sovrapposizioni: questi controlli
     * sono a carico di service::GestorePrenotazioni.
     *
     * @param[in] p La prenotazione da aggiungere.
     *
     * @pre p != null
     * @pre La prenotazione non è già presente nell'archivio.
     *
     * @post La prenotazione è presente nell'archivio.
     */
    public void aggiungiPrenotazione(Prenotazione p) {
        prenotazioni.add(p);
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio.
     *
     * @param[in] p La prenotazione da rimuovere.
     *
     * @pre p != null
     * @pre La prenotazione è presente nell'archivio.
     *
     * @post La prenotazione non è più presente nell'archivio.
     */
    public void rimuoviPrenotazione(Prenotazione p) {
        prenotazioni.remove(p);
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
     * @pre La lista non contiene elementi null.
     * @pre La lista non contiene riferimenti duplicati alla stessa
     * prenotazione.
     * @pre Nessuna delle prenotazioni indicate è già presente nell'archivio.
     *
     * @post Tutte le prenotazioni indicate sono presenti nell'archivio.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> prenotazioni) {
        this.prenotazioni.addAll(prenotazioni);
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
        this.prenotazioni.removeAll(prenotazioni);
    }
}
