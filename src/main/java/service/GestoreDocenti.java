/**
 * @file GestoreDocenti.java
 * @brief Logica applicativa per la gestione dei docenti.
 */
package service;

import java.util.*;
import model.*;
import persistence.*;

/**
 * @brief Gestisce inserimento, modifica, eliminazione e ricerca dei docenti.
 *
 * Verifica i vincoli sui dati dei docenti prima di modificare l'archivio e
 * salva l'archivio dopo ogni modifica riuscita. Se il salvataggio fallisce,
 * l'operazione viene annullata e l'archivio torna allo stato precedente. Il
 * servizio ConsultazionePrenotazioni viene utilizzato per individuare le
 * prenotazioni associate a un docente prima della sua eliminazione.
 *
 * Gli spazi iniziali e finali degli indirizzi e-mail e dei valori di ricerca
 * non vengono considerati, né nella validazione né nei confronti.I confronti
 * degli indirizzi e-mail non distinguono tra maiuscole e minuscole.
 */
public class GestoreDocenti {
    
    private static final String ERRORE_CAMPI_OBBLIGATORI = "Campi obbligatori non compilati: ";
    private static final String ERRORE_FORMATO_EMAIL
            = "L'indirizzo e-mail non è valido: deve contenere un solo carattere '@', nessuno spazio, "
            + "almeno un carattere prima della '@', almeno un carattere tra la '@' e l'ultimo punto "
            + "e almeno due lettere dopo l'ultimo punto.";
    private static final String ERRORE_VALORE_RICERCA = "Inserire il valore da cercare.";
    private static final String ERRORE_EMAIL_DUPLICATA = "Esiste già un docente, anche eliminato, con l'e-mail ";
    private static final String ERRORE_ELIMINAZIONE
            = "Il docente non può essere eliminato perché ha prenotazioni future o in corso.";
    
    private Archivio archivio;

    private Persistenza persistenza;

    private ConsultazionePrenotazioni consultazione;

    /**
     * @brief Crea il gestore dei docenti.
     *
     * @param[in] archivio Archivio su cui operare.
     * @param[in] persistenza Meccanismo di salvataggio dell'archivio.
     * @param[in] consultazione Servizio di consultazione delle prenotazioni.
     *
     * @pre archivio, persistenza e consultazione sono diversi da null
     */
    public GestoreDocenti(Archivio archivio, Persistenza persistenza, ConsultazionePrenotazioni consultazione) {
        this.archivio = archivio;
        this.persistenza = persistenza;
        this.consultazione = consultazione;
    }

    /**
     * @brief Modifica i dati di un docente registrato e salva l'archivio.
     *
     * I nuovi dati vengono copiati nell'oggetto docente esistente: le
     * prenotazioni associate continuano a riferirsi allo stesso docente, con i
     * dati aggiornati.
     *
     * L'indirizzo e-mail non è modificabile: nuoviDati riporta l'e-mail del
     * docente, e vengono copiati soltanto nome e cognome. Per questo la
     * modifica non può creare duplicati e non serve ricontrollare l'unicità
     * dell'e-mail.
     * 
     * 
     * @param[in] docente Il docente da modificare.
     * @param[in] nuoviDati Oggetto che contiene i nuovi valori dei campi.
     *
     * @throws DatiNonValidiException Se un campo obbligatorio è vuoto o
     * l'e-mail non ha un formato valido.
     * @throws DuplicatoException Se la nuova e-mail è già usata da un altro
     * docente, anche eliminato.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * il docente conserva i dati precedenti.
     *
     * @pre docente != null, nuoviDati != null e docente è registrato e non
     * eliminato
     * @post Se il metodo termina normalmente, docente ha i valori di nuoviDati
     * e l'archivio è stato salvato.
     */
    public void modifica(Docente docente, Docente nuoviDati) throws DatiNonValidiException, DuplicatoException, PersistenzaException {
        verificaDatiDocente(nuoviDati);
        String vecchioNome = docente.getNome();
        String vecchioCognome = docente.getCognome();
        docente.setNome(nuoviDati.getNome());
        docente.setCognome(nuoviDati.getCognome());
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            docente.setNome(vecchioNome);
            docente.setCognome(vecchioCognome);
            throw e;
        }
    }

    /**
     * @brief Elimina un docente e salva l'archivio.
     *
     * Se il docente non ha prenotazioni, viene rimosso definitivamente e la sua
     * e-mail torna disponibile. Se ha solo prenotazioni concluse, viene marcato
     * come eliminato e conservato per lo storico.
     *
     * @param[in] docente Il docente da eliminare.
     *
     * @throws OperazioneNonConsentitaException Se al docente sono associate
     * prenotazioni future o in corso; l'eccezione le riporta.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * il docente non viene eliminato.
     *
     * @pre docente != null e docente è registrato e non eliminato
     * @post Se il metodo termina normalmente, il docente non compare più tra i
     * docenti restituiti da getDocentiOrdinati().
     */
    public void elimina(Docente docente) throws OperazioneNonConsentitaException, PersistenzaException {
        List<Prenotazione> nonConcluse = consultazione.getPrenotazioniNonConcluse(docente);
        if (!nonConcluse.isEmpty()) {
            throw new OperazioneNonConsentitaException(ERRORE_ELIMINAZIONE, nonConcluse);
        }
        if (consultazione.filtraPerDocente(docente).isEmpty()) {
            archivio.rimuoviDocente(docente);
            try {
                persistenza.salva(archivio);
            } catch (PersistenzaException e) {
                archivio.aggiungiDocente(docente);
                throw e;
            }
        } else {
            docente.setEliminato(true);
            try {
                persistenza.salva(archivio);
            } catch (PersistenzaException e) {
                docente.setEliminato(false);
                throw e;
            }
        }
    }

    /**
     * @brief Restituisce i docenti registrati in ordine alfabetico.
     *
     *  L'ordinamento è per cognome e, a parità di cognome, per nome, senza
     * distinzione tra maiuscole e minuscole. Usa CognomeNomeComparator,
     * perché l'ordinamento naturale di Docente è per e-mail.
     *
     * @return I docenti non eliminati, ordinati.
     */
    public List<Docente> getDocentiOrdinati() {
        List<Docente> risultato = new ArrayList<>();
        for (Docente docente : archivio.getDocenti()) {
            if (!docente.isEliminato()) {
                risultato.add(docente);
            }
        }
        risultato.sort(new CognomeNomeComparator());
        return risultato;
    }

    /**
     * @brief Cerca i docenti il cui cognome contiene una sequenza di caratteri.
     *
     * La ricerca non distingue tra maiuscole e minuscole ed esclude i docenti
     * eliminati.
     *
     * @param[in] cognome La sequenza di caratteri da cercare.
     *
     * @return Lista dei docenti trovati, vuota se nessun docente soddisfa il
     * criterio di ricerca.
     *
     * @throws DatiNonValidiException Se cognome è null, vuoto o contiene solo
     * spazi.
     */
    public List<Docente> cercaPerCognome(String cognome) throws DatiNonValidiException {
        String cercato = normalizzaValoreRicerca(cognome);
        List<Docente> risultato = new ArrayList<>();
        for (Docente docente : getDocentiOrdinati()) {
            if (docente.getCognome().toLowerCase(Locale.ROOT).contains(cercato)) {
                risultato.add(docente);
            }
        }
        return risultato;
    }

    /**
     * @brief Cerca il docente con un dato indirizzo e-mail istituzionale.
     *
     * L'indirizzo deve coincidere interamente, senza distinzione tra maiuscole
     * e minuscole. I docenti eliminati sono esclusi.
     *
     * @param[in] email L'indirizzo e-mail da cercare.
     *
     * @return Il docente trovato, oppure null se nessun docente non eliminato
     * ha quell'indirizzo.
     *
     * @throws DatiNonValidiException Se email è null, vuota o contiene solo
     * spazi.
     */
    public Docente cercaPerEmail(String email) throws DatiNonValidiException {
        String cercato = normalizzaValoreRicerca(email);
        for (Docente docente : getDocentiOrdinati()) {
            if (docente.getEmail().trim().equalsIgnoreCase(cercato)) {
                return docente;
            }
        }
        return null;
    }

    /**
     * @brief Verifica che un indirizzo e-mail non sia già usato da un altro
     * docente.
     *
     * Il confronto avviene su tutti i docenti dell'archivio, compresi quelli
     * eliminati, senza distinzione tra maiuscole e minuscole. È usato solo
     * durante l'inserimento, perché l'e-mail di un docente registrato non è
     * modificabile.
     *
     * @param[in] email L'indirizzo da verificare.
     * @param[in] escluso Docente da non considerare nel confronto (il docente
     * in modifica), oppure null durante l'inserimento.
     *
     * @throws DuplicatoException Se un docente diverso da escluso ha già
     * quell'indirizzo.
     */
    private void verificaUnicitaEmail(String email) throws DuplicatoException {
        String cercato = email.trim();
        for (Docente docente : archivio.getDocenti()) {
            if (docente.getEmail().trim().equalsIgnoreCase(cercato)) {
                throw new DuplicatoException(ERRORE_EMAIL_DUPLICATA + cercato + ".");
            }
        }
    }

    /**
     * @brief Verifica la validità dei dati di un docente.
     *
     * Controlla che nome, cognome ed e-mail non siano vuoti e che l'e-mail
     * abbia un formato valido: un solo carattere '@', nessuno spazio, almeno un
     * carattere prima della '@', almeno un carattere tra la '@' e l'ultimo
     * punto e almeno due lettere dopo l'ultimo punto. È usato sia
     * dall'inserimento sia dalla modifica.
     *
     * @param[in] docente Il docente di cui verificare i dati.
     *
     * @throws DatiNonValidiException Se uno dei dati non è valido.
     */
    private void verificaDatiDocente(Docente docente) throws DatiNonValidiException {
        List<String> mancanti = new ArrayList<>();
        if (isVuoto(docente.getNome())) {
            mancanti.add("nome");
        }
        if (isVuoto(docente.getCognome())) {
            mancanti.add("cognome");
        }
        if (isVuoto(docente.getEmail())) {
            mancanti.add("indirizzo e-mail istituzionale");
        }
        if (!mancanti.isEmpty()) {
            throw new DatiNonValidiException(ERRORE_CAMPI_OBBLIGATORI + String.join(", ", mancanti) + ".");
        }
        if (!isFormatoEmailValido(docente.getEmail().trim())) {
            throw new DatiNonValidiException(ERRORE_FORMATO_EMAIL);
        }
    }

    /**
     * @brief Registra un nuovo docente e salva l'archivio.
     *
     * @param[in] docente Il docente da registrare.
     *
     * @throws DatiNonValidiException Se un campo obbligatorio è vuoto o
     * l'e-mail non ha un formato valido.
     * @throws DuplicatoException Se l'e-mail è già usata da un altro docente,
     * anche eliminato, senza distinzione tra maiuscole e minuscole.
     * @throws PersistenzaException Se il salvataggio fallisce; in questo caso
     * il docente non viene registrato.
     *
     * @pre docente != null
     * @pre Il docente non è già registrato e non è marcato come eliminato.
     * @post Se il metodo termina normalmente, il docente è presente
     * nell'archivio e l'archivio è stato salvato.
     */
    public void aggiungi(Docente docente) throws DatiNonValidiException, DuplicatoException, PersistenzaException {
        verificaDatiDocente(docente);
        verificaUnicitaEmail(docente.getEmail());
        archivio.aggiungiDocente(docente);
        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException e) {
            archivio.rimuoviDocente(docente);
            throw e;
        }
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
     * @brief Verifica il formato di un indirizzo e-mail.
     *
     * Il formato è valido se l'indirizzo contiene un solo carattere '@',
     * nessuno spazio, almeno un carattere prima della '@', almeno un carattere
     * tra la '@' e l'ultimo punto e almeno due lettere dopo l'ultimo punto.
     *
     * @param[in] email L'indirizzo da controllare, senza spazi iniziali e finali.
     * @return true se il formato è valido, false altrimenti.
     */
    private boolean isFormatoEmailValido(String email) {
        int chiocciola = email.indexOf('@');
        int ultimoPunto = email.lastIndexOf('.');
        if (chiocciola < 1 || chiocciola != email.lastIndexOf('@')) {
            return false;
        }
        if (ultimoPunto < chiocciola + 2) {
            return false;
        }
        String dopoUltimoPunto = email.substring(ultimoPunto + 1);
        if (dopoUltimoPunto.length() < 2) {
            return false;
        }
        for (char c : dopoUltimoPunto.toCharArray()) {
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) {
                return false;
            }
        }
        for (char c : email.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return false;
            }
        }
        return true;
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
