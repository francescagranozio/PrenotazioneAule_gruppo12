/**
 * @file GestorePrenotazioni.java
 * @brief Logica applicativa per l'inserimento e la cancellazione delle
 * prenotazioni.
 */
package service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.*;
import persistence.*;

/**
 * @brief Gestisce l'inserimento di prenotazioni singole e ricorrenti e la loro
 * cancellazione.
 *
 * Prima di registrare una prenotazione verifica i dati, che l'inizio non sia
 * nel passato e che non ci siano sovrapposizioni con altre prenotazioni della
 * stessa aula o dello stesso docente. Salva l'archivio dopo ogni modifica
 * riuscita; se il salvataggio fallisce, l'operazione viene annullata e
 * l'archivio torna allo stato precedente.
 *
 * Le prenotazioni non si modificano: per cambiarne una si cancella e se ne
 * inserisce una nuova. L'istante corrente è letto dall'orologio (Clock)
 * ricevuto nel costruttore e non direttamente dall'orologio di sistema, così i
 * test possono fissarlo e verificare i comportamenti che dipendono dall'istante
 * corrente.
 * 
 * @invariant archivio != null e persistenza != null e orologio != null
 */
public class GestorePrenotazioni {

    /** Durata massima esclusa di una prenotazione, e passo della ricorrenza. */
    private static final int GIORNI_SETTIMANA = 7;
    private static final Duration DURATA_MASSIMA = Duration.ofDays(GIORNI_SETTIMANA);

    private static final String ERRORE_CAMPI_OBBLIGATORI = "Campi obbligatori non compilati: ";
    private static final String ERRORE_INTERVALLO = "La data e l'ora di fine devono essere successive a quelle di inizio.";
    private static final String ERRORE_DURATA = "La durata di una prenotazione deve essere inferiore a sette giorni.";
    private static final String ERRORE_AULA_ELIMINATA = "L'aula selezionata è stata eliminata.";
    private static final String ERRORE_DOCENTE_ELIMINATO = "Il docente selezionato è stato eliminato.";
    private static final String ERRORE_INIZIO_PASSATO = "Non si può prenotare con un inizio nel passato.";
    private static final String ERRORE_DATA_TERMINE_MANCANTE = "La data di termine della ricorrenza è obbligatoria.";
    private static final String ERRORE_DATA_TERMINE
            = "La data di termine deve essere uguale o successiva alla data della prima occorrenza.";
    private static final String ERRORE_SOVRAPPOSIZIONE = "La prenotazione si sovrappone ad altre prenotazioni.";
    private static final String ERRORE_CANCELLAZIONE = "Si possono cancellare solo le prenotazioni non ancora iniziate.";
    private static final String ERRORE_NON_IN_SERIE = "La prenotazione non appartiene a una serie ricorrente.";

    private final Archivio archivio;
    private final Persistenza persistenza;
    private final Clock orologio;

    /**
     * @brief Crea il gestore delle prenotazioni utilizzando l'orologio passato
     * come parametro.
     *
     * @param[in] archivio Archivio su cui operare.
     * @param[in] persistenza Meccanismo di salvataggio dell'archivio.
     * @param[in] orologio Orologio da cui leggere l'istante corrente.
     * 
     * @pre archivio != null e persistenza != null e orologio != null
     * @post Il gestore utilizza l'archivio, il meccanismo di persistenza e
     * l'orologio ricevuti come parametri.
     */

    public GestorePrenotazioni(Archivio archivio, Persistenza persistenza, Clock orologio) {
        this.archivio = archivio;
        this.persistenza = persistenza;
        this.orologio = orologio;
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
     * @pre L'aula e il docente di p, se presenti, sono oggetti dell'archivio.
     * @post Se il metodo termina normalmente, p è presente nell'archivio e
     * l'archivio è stato salvato.
     * @post Se il metodo lancia un'eccezione, l'archivio è invariato.
     */
    public void inserisciSingola(Prenotazione p) throws DatiNonValidiException, OperazioneNonConsentitaException, SovrapposizioneException, PersistenzaException {
        verificaDatiPrenotazione(p, LocalDateTime.now(orologio));
        verificaSovrapposizioni(Collections.singletonList(p));
        archivio.aggiungiPrenotazione(p);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviPrenotazione(p);
            throw e;
        }
    }

    /**
     * @brief Registra una serie di prenotazioni settimanali e salva l'archivio.
     *
     * A partire dalla prima occorrenza, genera un'occorrenza ogni sette giorni,
     * con stessa aula, docente, tipo e denominazione, finché la data di inizio
     * è uguale o precedente alla data di termine. Se anche una sola occorrenza
     * è in conflitto, l'intera serie viene rifiutata e l'archivio non cambia.
     * 
     * @param[in] prima La prima occorrenza della serie. Se l'operazione ha
     * successo, risulta associata alla serie ed è presente nell'archivio.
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
     * @pre L'aula e il docente di prima, se presenti, sono oggetti
     * dell'archivio.
     * @post Se il metodo termina normalmente, tutte le occorrenze sono presenti
     * nell'archivio, appartengono alla stessa serie e l'archivio è stato
     * salvato.
     * @post Se il metodo termina con un'eccezione, prima.getSerie() == null e
     * l'archivio conserva lo stato precedente.
     */
    public void inserisciRicorrente(Prenotazione prima, LocalDate dataTermine) throws DatiNonValidiException, OperazioneNonConsentitaException, SovrapposizioneException, PersistenzaException {
    verificaDatiPrenotazione(prima, LocalDateTime.now(orologio));
        if (dataTermine == null) {
            throw new DatiNonValidiException(ERRORE_DATA_TERMINE_MANCANTE);
        }
        if (dataTermine.isBefore(prima.getInizio().toLocalDate())) {
            throw new DatiNonValidiException(ERRORE_DATA_TERMINE);
        }
        List<Prenotazione> occorrenze = generaOccorrenze(prima, dataTermine);
        verificaSovrapposizioni(occorrenze);

        SerieRicorrente serie = new SerieRicorrente(dataTermine);
        for (Prenotazione occorrenza : occorrenze) {
            occorrenza.setSerie(serie);
        }
        archivio.aggiungiPrenotazioni(occorrenze);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviPrenotazioni(occorrenze);
            for (Prenotazione occorrenza : occorrenze) {
                occorrenza.setSerie(null);
            }
            throw e;
        }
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
     * la prenotazione non viene cancellata e l'archivio torna allo stato
     * precedente.
     *
     * @pre p != null e p è presente nell'archivio
     * @post Se il metodo termina normalmente, p non è più presente
     * nell'archivio, le altre occorrenze della sua eventuale serie restano
     * invariate e l'archivio è stato salvato.
     */
    public void cancella(Prenotazione p) throws OperazioneNonConsentitaException, PersistenzaException {
    if (p.getStato(LocalDateTime.now(orologio)) != StatoPrenotazione.FUTURA) {
            throw new OperazioneNonConsentitaException(ERRORE_CANCELLAZIONE);
        }
        archivio.rimuoviPrenotazione(p);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            archivio.aggiungiPrenotazione(p);
            throw e;
        }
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
    LocalDateTime adesso = LocalDateTime.now(orologio);
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione altra : archivio.getPrenotazioni()) {
            if (altra.getSerie() == p.getSerie() && altra.getInizio().isAfter(adesso)) {
                risultato.add(altra);
            }
        }
        risultato.sort(Comparator.comparing(Prenotazione::getInizio));
        return risultato;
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
     * @param[in] istanteCorrente L'istante di riferimento dell'operazione.
     *
     * @throws DatiNonValidiException Se un dato non è valido.
     * @throws OperazioneNonConsentitaException Se l'inizio precede l'istante
     * corrente.
     * @pre p != null
     */
    private void verificaDatiPrenotazione(Prenotazione p, LocalDateTime istanteCorrente) throws DatiNonValidiException, OperazioneNonConsentitaException {
        List<String> mancanti = new ArrayList<>();
        if (p.getAula() == null) {
            mancanti.add("aula");
        }
        if (p.getDocente() == null) {
            mancanti.add("docente");
        }
        if (p.getTipo() == null) {
            mancanti.add("tipo di attività");
        }
        if (p.getDenominazione() == null || p.getDenominazione().trim().isEmpty()) {
            mancanti.add("denominazione dell'attività");
        }
        if (p.getInizio() == null) {
            mancanti.add("data e ora di inizio");
        }
        if (p.getFine() == null) {
            mancanti.add("data e ora di fine");
        }
        if (!mancanti.isEmpty()) {
            throw new DatiNonValidiException(ERRORE_CAMPI_OBBLIGATORI + String.join(", ", mancanti) + ".");
        }
        if (!p.getFine().isAfter(p.getInizio())) {
            throw new DatiNonValidiException(ERRORE_INTERVALLO);
        }
        if (Duration.between(p.getInizio(), p.getFine()).compareTo(DURATA_MASSIMA) >= 0) {
            throw new DatiNonValidiException(ERRORE_DURATA);
        }
        if (p.getAula().isEliminata()) {
            throw new DatiNonValidiException(ERRORE_AULA_ELIMINATA);
        }
        if (p.getDocente().isEliminato()) {
            throw new DatiNonValidiException(ERRORE_DOCENTE_ELIMINATO);
        }
        if (p.getInizio().isBefore(istanteCorrente)) {
            throw new OperazioneNonConsentitaException(ERRORE_INIZIO_PASSATO);
        }
    }



    /**
     * @brief Cancella tutte le occorrenze future di una serie e salva l'archivio. 
     * 
     * Vengono cancellate esclusivamente le occorrenze il cui inizio
     * è successivo all'istante di riferimento dell'operazione. Le occorrenze in
     * corso o concluse della serie restano invariate.
     *
     * @param[in] p Un'occorrenza futura della serie.
     *
     * @return Il numero effettivo di occorrenze cancellate. Restituisce zero se
     * non esistono occorrenze future da cancellare.
     *
     * @throws OperazioneNonConsentitaException Se p non appartiene a una serie.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * nessuna occorrenza viene cancellata.
     *
     * @pre p != null e p è presente nell'archivio
     * @post Se il metodo termina normalmente,nessuna occorrenza della serie con
     * inizio successivo all'istante di riferimento dell'operazione è presente
     * nell'archivio.
     * @post Il valore restituito corrisponde al numero effettivo di occorrenze
     * cancellate.
     * @post Se non vi sono occorrenze future, il metodo restituisce zero e
     * l'archivio non viene modificato né salvato.
     */
    public int cancellaOccorrenzeFuture(Prenotazione p) throws OperazioneNonConsentitaException, PersistenzaException {
            if (p.getSerie() == null) {
            throw new OperazioneNonConsentitaException(ERRORE_NON_IN_SERIE);
        }
        List<Prenotazione> future = getOccorrenzeFuture(p);
        if (future.isEmpty()) {
            return 0;
        }
        archivio.rimuoviPrenotazioni(future);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            archivio.aggiungiPrenotazioni(future);
            throw e;
        }
        return future.size();
    }

    /**
     * @brief Genera tutte le occorrenze di una serie settimanale.
     *
     * Ogni occorrenza è spostata di sette giorni rispetto alla precedente e ha
     * gli stessi dati della prima.
     *
     * Le occorrenze generate non sono associate ad alcuna serie e non sono
     * inserite nell'archivio.
     *
     * @param[in] prima La prima occorrenza della serie.
     * @param[in] dataTermine Data di termine della ricorrenza, inclusa.
     *
     * @return Le occorrenze in ordine cronologico, a partire da prima.
     *
     * @pre prima != null, dataTermine != null e dataTermine non precede la data
     * di inizio di prima
     */
    private List<Prenotazione> generaOccorrenze(Prenotazione prima, LocalDate dataTermine) {
        List<Prenotazione> occorrenze = new ArrayList<>();
        occorrenze.add(prima);
        LocalDateTime inizio = prima.getInizio().plusDays(GIORNI_SETTIMANA);
        LocalDateTime fine = prima.getFine().plusDays(GIORNI_SETTIMANA);
        while (!inizio.toLocalDate().isAfter(dataTermine)) {
            occorrenze.add(new Prenotazione(prima.getAula(), prima.getDocente(), prima.getTipo(),
                    prima.getDenominazione(), inizio, fine));
            inizio = inizio.plusDays(GIORNI_SETTIMANA);
            fine = fine.plusDays(GIORNI_SETTIMANA);
        }
        return occorrenze;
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
     * @pre nuove != null e ogni elemento della lista è diverso da null
     */
    private void verificaSovrapposizioni(List<Prenotazione> nuove) throws SovrapposizioneException {
    Set<Prenotazione> conflittiAula = new LinkedHashSet<>();
        Set<Prenotazione> conflittiDocente = new LinkedHashSet<>();
        for (Prenotazione nuova : nuove) {
            for (Prenotazione esistente : archivio.getPrenotazioni()) {
                if (esistente.siSovrappone(nuova.getInizio(), nuova.getFine())) {
                    if (esistente.getAula().equals(nuova.getAula())) {
                        conflittiAula.add(esistente);
                    }
                    if (esistente.getDocente().equals(nuova.getDocente())) {
                        conflittiDocente.add(esistente);
                    }
                }
            }
        }
        if (!conflittiAula.isEmpty() || !conflittiDocente.isEmpty()) {
            List<Prenotazione> listaAula = new ArrayList<>(conflittiAula);
            List<Prenotazione> listaDocente = new ArrayList<>(conflittiDocente);
            listaAula.sort(Comparator.comparing(Prenotazione::getInizio));
            listaDocente.sort(Comparator.comparing(Prenotazione::getInizio));
            throw new SovrapposizioneException(ERRORE_SOVRAPPOSIZIONE, listaAula, listaDocente);
        }
    }
}
