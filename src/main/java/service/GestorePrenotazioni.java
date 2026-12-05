/**
 * @file GestorePrenotazioni.java
 * @brief Logica applicativa per l'inserimento e la cancellazione delle
 * prenotazioni.
 */
package service;
package service;


import java.time.LocalDate;
import java.util.List;
import model.*;
import persistence.*;
/**
 * @brief Gestisce l'inserimento di prenotazioni singole e ricorrenti e la
 * loro cancellazione.
 *
 * Prima di registrare una prenotazione verifica i dati, che l'inizio non sia
 * nel passato e che non ci siano sovrapposizioni con altre prenotazioni della
 * stessa aula o dello stesso docente. Salva l'archivio dopo ogni modifica
 * riuscita; se il salvataggio fallisce, l'operazione viene annullata e
 * l'archivio torna allo stato precedente.
 *
 * Le prenotazioni non si modificano: per cambiarne una si cancella e se ne
 * inserisce una nuova.
 */


public class GestorePrenotazioni {

    private Archivio archivio;      //archivio su cui operare

    private Persistenza persistenza;    //meccanismo di salvataggio
    /**
     * @brief Crea il gestore delle prenotazioni.
     *
     * @param[in] archivio Archivio su cui operare.
     * @param[in] persistenza Meccanismo di salvataggio dell'archivio.
     *
     * @pre archivio != null e persistenza != null
     */


    public GestorePrenotazioni(Archivio archivio, Persistenza persistenza) {
    }
     /**
     * @brief Registra una prenotazione singola e salva l'archivio.
     *
     * @param[in] p La prenotazione da registrare.
     *
     * @throws DatiNonValidiException Se un campo è mancante o vuoto, se la fine
     * non segue l'inizio, se la durata non è inferiore a sette giorni o se
     * l'aula o il docente sono eliminati.
     * @throws OperazioneNonConsentitaException Se l'inizio precede l'istante
     * corrente.
     * @throws SovrapposizioneException Se la prenotazione si sovrappone a
     * un'altra della stessa aula o dello stesso docente.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * la prenotazione non viene registrata.
     *
     * @pre p != null e p.getSerie() == null
     * @post Se il metodo termina normalmente, p è presente nell'archivio e
     * l'archivio è stato salvato.
     */


    public void inserisciSingola(Prenotazione p) throws DatiNonValidiException, OperazioneNonConsentitaException, SovrapposizioneException, PersistenzaException {
    }
       /**
     * @brief Registra una serie di prenotazioni settimanali e salva
     * l'archivio.
     *
     * A partire dalla prima occorrenza, genera un'occorrenza ogni sette
     * giorni, con stessa aula, docente, tipo e denominazione, finché la data
     * di inizio è uguale o precedente alla data di termine. Se anche una sola
     * occorrenza è in conflitto, l'intera serie viene rifiutata e l'archivio
     * non cambia.
     *
     * @param[in] prima La prima occorrenza della serie.
     * @param[in] dataTermine Data di termine della ricorrenza, inclusa.
     *
     * @throws DatiNonValidiException Se i dati della prima occorrenza non sono
     * validi (come in inserisciSingola()), se dataTermine è null o se precede
     * la data di inizio della prima occorrenza.
     * @throws OperazioneNonConsentitaException Se l'inizio della prima
     * occorrenza precede l'istante corrente.
     * @throws SovrapposizioneException Se almeno un'occorrenza si sovrappone a
     * un'altra prenotazione della stessa aula o dello stesso docente;
     * l'eccezione riporta tutti i conflitti trovati.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * nessuna occorrenza viene registrata.
     *
     * @pre prima != null e prima.getSerie() == null
     * @post Se il metodo termina normalmente, tutte le occorrenze sono presenti
     * nell'archivio, appartengono alla stessa serie e l'archivio è stato
     * salvato.
     */

    
    public void inserisciRicorrente(Prenotazione prima, LocalDate dataTermine) throws DatiNonValidiException, OperazioneNonConsentitaException, SovrapposizioneException, PersistenzaException  {
    }
     /**
     * @brief Cancella una singola prenotazione futura e salva l'archivio.
     *
     * Se la prenotazione appartiene a una serie, le altre occorrenze restano
     * invariate.
     *
     * @param[in] p La prenotazione da cancellare.
     *
     * @throws OperazioneNonConsentitaException Se la prenotazione è già
     * iniziata o conclusa.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * la prenotazione non viene cancellata.
     *
     * @pre p != null e p è presente nell'archivio
     * @post Se il metodo termina normalmente, p non è più presente
     * nell'archivio e l'archivio è stato salvato.
     */

    public void cancella(Prenotazione p) throws OperazioneNonConsentitaException, PersistenzaException {
    }
     /**

      * @brief Restituisce le occorrenze future della serie a cui appartiene una
     * prenotazione.
     *
     * Serve all'interfaccia per indicare quante occorrenze verranno cancellate
     * prima di chiedere la conferma della cancellazione della serie.
     *
     * @param[in] p Un'occorrenza della serie.
     *
     * @return Le occorrenze della stessa serie il cui inizio segue l'istante
     * corrente, in ordine cronologico.
     *
     * @pre p != null e p.getSerie() != null
     */

    
    public List<Prenotazione> getOccorrenzeFuture(Prenotazione p) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
     /**
     * @brief Verifica la validità dei dati di una prenotazione.
     *
     * Controlla che aula, docente, tipo, denominazione, inizio e fine siano
     * presenti, che la denominazione non sia vuota, che la fine segua l'inizio,
     * che la durata sia inferiore a sette giorni, che aula e docente non siano
     * eliminati e che l'inizio non preceda l'istante corrente.
     *
     * @param[in] p La prenotazione da verificare.
     *
     * @throws DatiNonValidiException Se un dato non è valido.
     * @throws OperazioneNonConsentitaException Se l'inizio precede l'istante
     * corrente.
     */

    
    private void verificaDatiPrenotazione(Prenotazione p) throws DatiNonValidiException, OperazioneNonConsentitaException  {
    }
     /**
     * @brief Cancella tutte le occorrenze future di una serie e salva
     * l'archivio.
     *
     * Le occorrenze in corso o concluse della serie restano invariate.
     *
     * @param[in] p Un'occorrenza futura della serie.
     *
     * @throws OperazioneNonConsentitaException Se p non appartiene a una serie
     * o se è già iniziata o conclusa.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * nessuna occorrenza viene cancellata.
     *
     * @pre p != null e p è presente nell'archivio
     * @post Se il metodo termina normalmente, nessuna occorrenza futura della
     * serie è presente nell'archivio e l'archivio è stato salvato.
     */

    public void cancellaSerieFutura(Prenotazione p)throws OperazioneNonConsentitaException, PersistenzaException  {
    }
    /**
     * @brief Genera tutte le occorrenze di una serie settimanale.
     *
     * Crea una nuova SerieRicorrente e la assegna a ogni occorrenza, compresa
     * la prima. Ogni occorrenza è spostata di sette giorni rispetto alla
     * precedente, sia nell'inizio sia nella fine. Le occorrenze generate non
     * vengono inserite nell'archivio.
     *
     * @param[in] prima La prima occorrenza della serie.
     * @param[in] dataTermine Data di termine della ricorrenza, inclusa.
     *
     * @return Le occorrenze in ordine cronologico, a partire da prima.
     *
     * @pre prima != null, dataTermine != null e dataTermine non precede la
     * data di inizio di prima
     */

    private List<Prenotazione> generaOccorrenze(Prenotazione prima, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    
        /**
     * @brief Verifica che le nuove prenotazioni non si sovrappongano a quelle
     * presenti nell'archivio.
     *
     * Una nuova prenotazione è in conflitto con una esistente se riguarda la
     * stessa aula o lo stesso docente e gli intervalli si sovrappongono anche
     * parzialmente. Le occorrenze di una stessa serie non possono sovrapporsi
     * tra loro, perché ognuna dura meno di sette giorni.
     *
     * @param[in] nuove Le prenotazioni da verificare.
     *
     * @throws SovrapposizioneException Se c'è almeno un conflitto; l'eccezione
     * riporta tutti i conflitti, separati per aula e per docente.
     */
    private void verificaSovrapposizioni(List<Prenotazione> nuove) throws SovrapposizioneException {
    }
}
