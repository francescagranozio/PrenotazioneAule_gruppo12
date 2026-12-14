/**
 * @file Archivio.java
 * @brief Contenitore in memoria di aule, docenti e prenotazioni.
 */
package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
 * Le aule sono conservate in una mappa con chiave il codice, i docenti in una
 * mappa con chiave l'e-mail. Codice ed e-mail non sono modificabili, quindi la
 * chiave ricavata all'inserimento resta sempre valida. La chiave è il valore
 * senza spazi iniziali e finali e in minuscolo, come nei confronti svolti dai
 * gestori: "P3", "p3" e " P3 " individuano la stessa aula. Le mappe sono
 * LinkedHashMap, quindi aule e docenti sono restituiti nell'ordine di
 * inserimento.
 *
 * Le prenotazioni sono conservate in una lista. I metodi che le rimuovono le
 * cercano con equals(), come remove() e removeAll() delle collezioni: una
 * prenotazione è individuata da aula e inizio.
 *
 * Le collezioni sono dichiarate final: il riferimento a ciascuna non cambia
 * mai, cambia solo il suo contenuto.
 *
 * @invariant Le mappe di aule e docenti e la lista delle prenotazioni non sono
 * mai null.
 * @invariant Ogni aula è registrata con chiave il proprio codice normalizzato,
 * ogni docente con chiave la propria e-mail normalizzata.
 */
public class Archivio implements Serializable {
    
    private static final long serialVersionUID = 2L;

    private static final String ERRORE_AULA_PRESENTE = "Aula già presente nell'archivio: ";
    private static final String ERRORE_DOCENTE_PRESENTE = "Docente già presente nell'archivio: ";

    private final Map<String, Aula> aule;
    private final Map<String, Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Crea un archivio vuoto.
     *
     * @post Aule, docenti e prenotazioni sono inizializzati e vuoti.
     */
    public Archivio() {
        aule = new LinkedHashMap<>();
        docenti = new LinkedHashMap<>();
        prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce tutte le aule presenti nell'archivio.
     *
     * @return Una lista non modificabile delle aule registrate, comprese quelle
     * eliminate conservate nello storico, nell'ordine di inserimento. La lista
     * è vuota se non sono presenti aule. È una copia: non cambia se in seguito
     * l'archivio viene modificato.
     */
    public List<Aula> getAule() {
        return Collections.unmodifiableList(new ArrayList<>(aule.values()));
    }

    /**
     * @brief Restituisce l'aula con un dato codice.
     *
     * Il confronto non considera gli spazi iniziali e finali e non distingue
     * tra maiuscole e minuscole. Restituisce anche le aule eliminate conservate
     * nello storico.
     *
     * @param[in] codice Il codice dell'aula da cercare.
     *
     * @return L'aula con quel codice, oppure null se non è presente.
     *
     * @pre codice != null
     */
    public Aula getAula(String codice) {
        return aule.get(chiave(codice));
    }

    /**
     * @brief Restituisce tutti i docenti presenti nell'archivio.
     *
     * @return Una lista non modificabile dei docenti registrati, compresi
     * quelli eliminati conservati nello storico, nell'ordine di inserimento.
     * La lista è vuota se non sono presenti docenti. È una copia: non cambia se
     * in seguito l'archivio viene modificato.
     */
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(new ArrayList<>(docenti.values()));
    }

    /**
     * @brief Restituisce il docente con un dato indirizzo e-mail.
     *
     * Il confronto non considera gli spazi iniziali e finali e non distingue
     * tra maiuscole e minuscole. Restituisce anche i docenti eliminati
     * conservati nello storico.
     *
     * @param[in] email L'indirizzo e-mail del docente da cercare.
     *
     * @return Il docente con quell'indirizzo, oppure null se non è presente.
     *
     * @pre email != null
     */
    public Docente getDocente(String email) {
        return docenti.get(chiave(email));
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
     * @throws IllegalArgumentException Se l'archivio contiene già un'aula con
     * lo stesso codice; in questo caso l'archivio non cambia.
     *
     * @pre aula != null e aula.getCodice() != null
     * @pre Nessuna aula dell'archivio ha lo stesso codice.
     *
     * @post L'aula è presente nell'archivio e getAula(aula.getCodice())
     * la restituisce.
     */
    public void aggiungiAula(Aula aula) {
        String chiave = chiave(aula.getCodice());
        if (aule.containsKey(chiave)) {
            throw new IllegalArgumentException(ERRORE_AULA_PRESENTE + aula.getCodice());
        }
        aule.put(chiave, aula);
    }

    /**
     * @brief Rimuove definitivamente un'aula dall'archivio.
     *
     * Rimuove l'aula registrata con lo stesso codice, anche se è un oggetto
     * diverso da quello passato.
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
        aule.remove(chiave(aula.getCodice()));
    }

    /**
     * @brief Aggiunge un docente all'archivio.
     *
     * Non verifica la validità dei dati né l'unicità dell'e-mail: questi
     * controlli sono a carico di service::GestoreDocenti.
     *
     * @param[in] docente Il docente da aggiungere.
     *
     * @throws IllegalArgumentException Se l'archivio contiene già un docente
     * con la stessa e-mail; in questo caso l'archivio non cambia.
     *
     * @pre docente != null e docente.getEmail() != null
     * @pre Nessun docente dell'archivio ha la stessa e-mail.
     *
     * @post Il docente è presente nell'archivio e
     * getDocente(docente.getEmail()) lo restituisce.
     */
    public void aggiungiDocente(Docente docente) {
        String chiave = chiave(docente.getEmail());
        if (docenti.containsKey(chiave)) {
            throw new IllegalArgumentException(ERRORE_DOCENTE_PRESENTE + docente.getEmail());
        }
        docenti.put(chiave, docente);
    }

    /**
     * @brief Rimuove definitivamente un docente dall'archivio.
     *
     * Rimuove il docente registrato con la stessa e-mail, anche se è un
     * oggetto diverso da quello passato.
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
        docenti.remove(chiave(docente.getEmail()));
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

    /**
     * @brief Ricava la chiave con cui un codice o un'e-mail sono registrati.
     *
     * Toglie gli spazi iniziali e finali e porta il testo in minuscolo, come
     * fanno i gestori del package service nei confronti.
     *
     * @param[in] valore Il codice o l'e-mail.
     *
     * @return Il valore normalizzato.
     *
     * @pre valore != null
     */
    private static String chiave(String valore) {
        return valore.trim().toLowerCase(Locale.ROOT);
    }
}