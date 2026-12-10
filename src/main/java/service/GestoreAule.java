/**
 * @file GestoreAule.java
 * @brief Logica applicativa per la gestione delle aule.
 */
package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.*;
import persistence.*;

/**
 * @brief Gestisce inserimento, modifica, eliminazione e ricerca delle aule.
 *
 * Verifica i vincoli sui dati delle aule prima di modificare l'archivio e salva
 * l'archivio dopo ogni modifica riuscita. Se il salvataggio fallisce,
 * l'operazione viene annullata e l'archivio torna allo stato precedente.
 *
 * Gli spazi iniziali e finali dei codici e dei valori di ricerca non vengono
 * considerati, né nella validazione né nei confronti.
 *
 * I metodi che restituiscono liste restituiscono una lista vuota in assenza di
 * risultati, mai null.
 */
public class GestoreAule {
    
    private static final String ERRORE_CAMPI_OBBLIGATORI = "Campi obbligatori non compilati: ";
    private static final String ERRORE_CAPIENZA = "La capienza deve essere un numero intero positivo.";
    private static final String ERRORE_CAPIENZA_MINIMA = "La capienza minima deve essere un numero intero positivo.";
    private static final String ERRORE_VALORE_RICERCA = "Inserire il valore da cercare.";
    private static final String ERRORE_CODICE_DUPLICATO = "Esiste già un'aula, anche eliminata, con il codice ";
    private static final String ERRORE_ELIMINAZIONE = "L'aula non può essere eliminata perché ha prenotazioni future o in corso.";

    private final Archivio archivio;
    private final Persistenza persistenza;
    private final ConsultazionePrenotazioni consultazione;

    /**
     * @brief Crea il gestore delle aule.
     *
     * @param[in] archivio Archivio su cui operare.
     * @param[in] persistenza Meccanismo di salvataggio dell'archivio.
     * @param[in] consultazione Servizio di consultazione delle prenotazioni.
     *
     * @pre archivio, persistenza e consultazione sono diversi da null
     */
    public GestoreAule(Archivio archivio, Persistenza persistenza, ConsultazionePrenotazioni consultazione) {
        this.archivio = archivio;
        this.persistenza = persistenza;
        this.consultazione = consultazione;
    }

    /**
     * @brief Registra una nuova aula e salva l'archivio.
     *
     * @param[in] aula L'aula da registrare.
     *
     * @throws DatiNonValidiException Se codice, nome o edificio sono null,
     * vuoti o contengono soltanto spazi, oppure se la capienza è minore o
     * uguale a zero.
     * @throws DuplicatoException Se il codice è già usato da un'altra aula,
     * anche eliminata, senza distinzione tra maiuscole e minuscole.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * l'aula non viene registrata.
     *
     * @pre aula != null
     * @pre L'aula non è già registrata e non è marcata come eliminata.
     * @post L'aula è presente nell'archivio e l'archivio è stato salvato.
     */
    public void aggiungi(Aula aula) throws DatiNonValidiException, DuplicatoException, PersistenzaException {
        verificaDatiAula(aula);
        verificaUnicitaCodice(aula.getCodice());
        archivio.aggiungiAula(aula);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviAula(aula);
            throw e;
        }
    }

    /**
     * @brief Modifica i dati di un'aula registrata e salva l'archivio.
     *
     * Verifica nuovamente la validità dei nuovi dati mediante verificaModifica().
     * 
     * Il codice identificativo non è modificabile: nuoviDati riporta il codice
     * dell'aula, e vengono copiati soltanto nome, edificio, piano e capienza.
     * Per questo la modifica non può creare duplicati e non serve ricontrollare
     * l'unicità del codice.
     *
     * I nuovi dati vengono copiati nell'oggetto aula esistente: le prenotazioni
     * associate continuano a riferirsi alla stessa aula, con i dati aggiornati.
     *
     * @param[in] aula L'aula da modificare.
     * @param[in] nuoviDati Oggetto che contiene i nuovi valori dei campi.
     *
     * @throws DatiNonValidiException Se un campo obbligatorio è vuoto o la
     * capienza non è un intero positivo.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * l'aula conserva i dati precedenti.
     *
     * @pre aula != null e nuoviDati != null
     * @pre L'aula è registrata e non eliminata.
     * @pre nuoviDati.equals(aula): nuoviDati ha lo stesso codice dell'aula.
     * @pre L'eventuale conferma richiesta per la presenza di prenotazioni
     * future o in corso è stata ottenuta.
     *
     * @post Il nome, l'edificio, il piano e la capienza dell'aula
     * assumono i corrispondenti valori di nuoviDati; il codice resta invariato.
     * @post Le associazioni con le prenotazioni rimangono inalterate.
     * @post L'archivio è stato salvato.
     */
    public void modifica(Aula aula, Aula nuoviDati) throws DatiNonValidiException, PersistenzaException {
        verificaModifica(aula, nuoviDati);
        String vecchioNome = aula.getNome();
        String vecchioEdificio = aula.getEdificio();
        int vecchioPiano = aula.getPiano();
        int vecchiaCapienza = aula.getCapienza();
        copiaDati(nuoviDati.getNome(), nuoviDati.getEdificio(), nuoviDati.getPiano(), nuoviDati.getCapienza(), aula);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            copiaDati(vecchioNome, vecchioEdificio, vecchioPiano, vecchiaCapienza, aula);
            throw e;
        }
    }

    /**
     * @brief Verifica la validità dei nuovi dati di un'aula registrata.
     *
     * Controlla la validità dei nuovi dati, senza modificare l'aula o l'archivio.
     * Non controlla l'unicità del codice, perchè il codice non è modificabile.
     *
     * È utilizzato prima dell'eventuale richiesta di conferma della modifica di
     * un'aula con prenotazioni future o in corso.
     *
     * @param[in] aula L'aula da modificare.
     * @param[in] nuoviDati Oggetto che contiene i nuovi valori dei campi.
     *
     * @throws DatiNonValidiException Se codice, nome o edificio sono null,
     * vuoti o contengono soltanto spazi, oppure se la capienza è minore o
     * uguale a zero.
     *
     * @pre aula != null e nuoviDati != null
     * @pre L'aula è registrata e non eliminata.
     * @pre nuoviDati.equals(aula): nuoviDati ha lo stesso codice dell'aula.
     *
     * @post L'aula, i nuovi dati e l'archivio rimangono invariati, anche in
     * caso di eccezione.
     */
    public void verificaModifica(Aula aula, Aula nuoviDati) throws DatiNonValidiException {
        verificaDatiAula(nuoviDati);
    }

    /**
     * @brief Elimina un'aula e salva l'archivio.
     *
     * Se l'aula non ha prenotazioni, viene rimossa definitivamente e il suo
     * codice torna disponibile. Se ha solo prenotazioni concluse, viene marcata
     * come eliminata e conservata per lo storico.
     *
     * @param[in] aula L'aula da eliminare.
     *
     * @throws OperazioneNonConsentitaException Se all'aula sono associate
     * prenotazioni future o in corso; l'eccezione le riporta.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * l'aula non viene eliminata.
     *
     * @pre aula != null
     * @pre L'aula è registrata e non eliminata.
     *
     * @post L'aula non compare più tra quelle restituite da getAule().
     * @post Se l'aula ha prenotazioni concluse, le relative associazioni
     * vengono conservate.
     * @post L'archivio è stato salvato.
     */
    public void elimina(Aula aula) throws OperazioneNonConsentitaException, PersistenzaException {
        List<Prenotazione> nonConcluse = consultazione.getPrenotazioniNonConcluse(aula);
        if (!nonConcluse.isEmpty()) {
            throw new OperazioneNonConsentitaException(ERRORE_ELIMINAZIONE, nonConcluse);
        }
        if (consultazione.filtraPerAula(aula).isEmpty()) {
            archivio.rimuoviAula(aula);
            try {
                persistenza.salva(archivio);
            } catch (PersistenzaException e) {
                archivio.aggiungiAula(aula);
                throw e;
            }
        } else {
            aula.setEliminata(true);
            try {
                persistenza.salva(archivio);
            } catch (PersistenzaException e) {
                aula.setEliminata(false);
                throw e;
            }
        }
    }

    /**
     * @brief Restituisce le aule registrate.
     *
     * @return Le aule non eliminate.
     */
    public List<Aula> getAule() {
        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            if (!aula.isEliminata()) {
                risultato.add(aula);
            }
        }
        return risultato;
    }

    /**
     * @brief Cerca le aule il cui nome contiene una sequenza di caratteri.
     *
     * La ricerca non distingue tra maiuscole e minuscole ed esclude le aule
     * eliminate.
     *
     * @param[in] nome La sequenza di caratteri da cercare.
     *
     * @return Le aule che soddisfano i criteri di ricerca.
     *
     * @throws DatiNonValidiException Se nome è null, vuoto o contiene solo
     * spazi.
     */
    public List<Aula> cercaPerNome(String nome) throws DatiNonValidiException {
        String cercato = normalizzaValoreRicerca(nome);
        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : getAule()) {
            if (aula.getNome().toLowerCase(Locale.ROOT).contains(cercato)) {
                risultato.add(aula);
            }
        }
        return risultato;
    }

    /**
     * @brief Cerca le aule con capienza almeno pari a un valore minimo.
     *
     * La ricerca esclude le aule eliminate.
     *
     * @param[in] capienzaMinima La capienza minima richiesta.
     *
     * @return Le aule con capienza maggiore o uguale a capienzaMinima.
     *
     * @throws DatiNonValidiException Se capienzaMinima è minore o uguale a
     * zero.
     */
    public List<Aula> cercaPerCapienzaMinima(int capienzaMinima) throws DatiNonValidiException {
        if (capienzaMinima <= 0) {
            throw new DatiNonValidiException(ERRORE_CAPIENZA_MINIMA);
        }
        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : getAule()) {
            if (aula.getCapienza() >= capienzaMinima) {
                risultato.add(aula);
            }
        }
        return risultato;
    }

    /**
     * @brief Cerca l'aula con un dato codice identificativo.
     *
     * Il codice deve coincidere interamente, senza distinzione tra maiuscole e
     * minuscole. Le aule eliminate sono escluse.
     *
     * @param[in] codice Il codice da cercare.
     *
     * @return L'aula trovata, oppure null se nessuna aula non eliminata ha quel
     * codice.
     *
     * @throws DatiNonValidiException Se codice è null, vuoto o contiene solo
     * spazi.
     */
    public Aula cercaPerCodice(String codice) throws DatiNonValidiException {
        String cercato = normalizzaValoreRicerca(codice);
        for (Aula aula : getAule()) {
            if (aula.getCodice().trim().equalsIgnoreCase(cercato)) {
                return aula;
            }
        }
        return null;
    }

    /**
     * @brief Verifica che un codice non sia già usato da un'altra aula.
     *
     * Il confronto avviene su tutte le aule dell'archivio, comprese quelle
     * eliminate, senza distinzione tra maiuscole e minuscole. È usato solo
     * durante l'inserimento, perché il codice di un'aula registrata non è
     * modificabile.
     *
     * @param[in] codice Il codice da verificare.
     *
     * @throws DuplicatoException Se un'aula dell'archivio ha già quel codice.
     * 
     * @pre Il codice è stato validato
     */
    private void verificaUnicitaCodice(String codice) throws DuplicatoException {
        String cercato = codice.trim();
        for (Aula aula : archivio.getAule()) {
            if (aula.getCodice().trim().equalsIgnoreCase(cercato)) {
                throw new DuplicatoException(ERRORE_CODICE_DUPLICATO + cercato + ".");
            }
        }
    }

    /**
     * @brief Verifica la validità dei dati di un'aula.
     *
     * Controlla che codice, nome ed edificio non siano vuoti e che la capienza
     * sia un intero positivo. È usato sia dall'inserimento sia dalla modifica.
     *
     * @param[in] aula L'aula di cui verificare i dati.
     *
     * @throws DatiNonValidiException Se uno dei dati non è valido.
     *
     * @pre aula != null
     */
    private void verificaDatiAula(Aula aula) throws DatiNonValidiException {
        List<String> mancanti = new ArrayList<>();
        if (isVuoto(aula.getCodice())) {
            mancanti.add("codice identificativo");
        }
        if (isVuoto(aula.getNome())) {
            mancanti.add("nome");
        }
        if (isVuoto(aula.getEdificio())) {
            mancanti.add("edificio");
        }
        if (!mancanti.isEmpty()) {
            throw new DatiNonValidiException(ERRORE_CAMPI_OBBLIGATORI + String.join(", ", mancanti) + ".");
        }
        if (aula.getCapienza() <= 0) {
            throw new DatiNonValidiException(ERRORE_CAPIENZA);
        }
    }
    
    /**
     * @brief Copia nome, edificio, piano e capienza in un'aula.
     *
     * Usato sia per applicare una modifica sia per ripristinare i dati
     * precedenti se il salvataggio fallisce. Il codice non viene toccato.
     *
     * @param[in] nome Il nome da impostare.
     * @param[in] edificio L'edificio da impostare.
     * @param[in] piano Il piano da impostare.
     * @param[in] capienza La capienza da impostare.
     * @param[in,out] aula L'aula da aggiornare.
     */
    private void copiaDati(String nome, String edificio, int piano, int capienza, Aula aula) {
        aula.setNome(nome);
        aula.setEdificio(edificio);
        aula.setPiano(piano);
        aula.setCapienza(capienza);
    }

    /**
     * @brief Controlla un valore di ricerca testuale e lo prepara al
     * confronto.
     *
     * @param[in] valore Il valore inserito dall'utente.
     *
     * @return Il valore senza spazi iniziali e finali, in minuscolo.
     *
     * @throws DatiNonValidiException Se il valore è null, vuoto o contiene solo
     * spazi.
     */
    private String normalizzaValoreRicerca(String valore) throws DatiNonValidiException {
        if (isVuoto(valore)) {
            throw new DatiNonValidiException(ERRORE_VALORE_RICERCA);
        }
        return valore.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Indica se un testo è assente o contiene solo spazi.
     *
     * @param[in] testo Il testo da controllare.
     *
     * @return true se testo è null, vuoto o composto solo da spazi.
     */
    private boolean isVuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }
}
