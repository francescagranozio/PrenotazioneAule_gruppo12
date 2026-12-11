/**
 * @file ConsultazionePrenotazioni.java
 * @brief Servizio per la consultazione delle prenotazioni e delle aule
 * disponibili.
 */
package service;

import java.time.*;
import java.util.*;
import model.*;

/**
 * @brief Fornisce l'elenco delle prenotazioni, i filtri per aula e per docente
 * e la ricerca delle aule disponibili.
 *
 * Nessun metodo modifica l'archivio. Gli elenchi di prenotazioni sono in ordine
 * cronologico crescente di inizio.
 *
 * Le liste restituite sono indipendenti dalle liste interne dell'archivio, ma
 * contengono riferimenti agli stessi oggetti. L'istante corrente, usato per
 * distinguere le prenotazioni concluse da quelle future o in corso, è letto
 * dall'orologio ricevuto nel costruttore, così i test possono fissarlo.
 *
 * @invariant archivio != null e orologio != null
 */
public class ConsultazionePrenotazioni {
    private static final String ERRORE_PARAMETRI_MANCANTI
            = "Data, ora di inizio e ora di fine sono obbligatorie.";
    private static final String ERRORE_FASCIA_ORARIA
            = "L'ora di fine deve essere successiva all'ora di inizio.";
    private static final String ERRORE_CAPIENZA_MINIMA
            = "La capienza minima deve essere un numero intero positivo.";

    /** Ordine cronologico crescente di inizio. */
    private static final Comparator<Prenotazione> PER_INIZIO
            = Comparator.comparing(Prenotazione::getInizio);


    private final Archivio archivio;
    private final Clock orologio;

    /**
     * @brief Crea il servizio di consultazione.
     *
     * @param[in] archivio Archivio da consultare.
     * @param[in] orologio Orologio da cui leggere l'istante corrente.
     *
     * @pre archivio != null e orologio != null
     */
    public ConsultazionePrenotazioni(Archivio archivio, Clock orologio) {
    this.archivio= archivio;
    this.orologio= orologio;
    }

    /**
     * @brief Restituisce tutte le prenotazioni dell'archivio in ordine
     * cronologico crescente di inizio.
     *
     * @return Tutte le prenotazioni, ordinate per data e ora di inizio.
     * Restituisce una lista vuota se non esistono prenotazioni.
     */
    public List<Prenotazione> getPrenotazioniOrdinate() {
        List<Prenotazione> risultato = new ArrayList<>(archivio.getPrenotazioni());
        risultato.sort(PER_INIZIO);
        return risultato;
    }

    /**
     * @brief Restituisce le prenotazioni di un'aula.
     *
     * @param[in] aula L'aula selezionata, anche se eliminata.
     *
     * @return Tutte e sole le prenotazioni dell'aula, ordinate per inizio.
     * Restituisce una lista vuota se non esistono prenotazioni associate.
     * @pre aula != null
     */
    public List<Prenotazione> filtraPerAula(Aula aula) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getAula().equals(aula)) {
                risultato.add(p);
            }
        }
        risultato.sort(PER_INIZIO);
        return risultato;

    }

    /**
     * @brief Restituisce le prenotazioni di un docente.
     *
     * @param[in] docente Il docente selezionato, anche se eliminato.
     *
     * @return Tutte e sole le prenotazioni del docente, ordinate per inizio.
     * Restituisce una lista vuota se non esistono prenotazioni associate.
     * @pre docente != null
     */
    public List<Prenotazione> filtraPerDocente(Docente docente) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getDocente().equals(docente)) {
                risultato.add(p);
            }
        }
        risultato.sort(PER_INIZIO);
        return risultato;
    }

    /**
     * @brief Cerca le aule libere in una fascia oraria con una capienza minima.
     *
     * Come cercaAuleDisponibili(LocalDate, LocalTime, LocalTime), ma
     * restituisce solo le aule con capienza maggiore o uguale a capienzaMinima.
     *
     * @param[in] data Data della ricerca, anche passata.
     * @param[in] oraInizio Orario di inizio della fascia.
     * @param[in] oraFine Orario di fine della fascia.
     * @param[in] capienzaMinima Capienza minima richiesta.
     *
     * @return Le aule non eliminate, libere nella fascia indicata e con
     * capienza sufficiente.Restituisce una lista vuota se non esistono aule che
     * soddisfano i criteri.
     *
     * @throws DatiNonValidiException Se un parametro è null, se oraFine non
     * segue oraInizio o se capienzaMinima non è un intero positivo.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, int capienzaMinima) throws DatiNonValidiException {
         if (capienzaMinima <= 0) {
            throw new DatiNonValidiException(ERRORE_CAPIENZA_MINIMA);
        }
        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : cercaAuleDisponibili(data, oraInizio, oraFine)) {
            if (aula.getCapienza() >= capienzaMinima) {
                risultato.add(aula);
            }
        }
        return risultato;
    }

    /**
     * @brief Restituisce le prenotazioni non concluse di un'aula.
     *
     * È usato da GestoreAule per verificare se un'aula può essere eliminata.
     *
     * @param[in] aula L'aula da controllare.
     *
     * @return Le prenotazioni future o in corso dell'aula rispetto all'istante
     * corrente, ordinate per inizio. Restituisce una lista vuota se non
     * esistono prenotazioni non concluse.
     *
     * @pre aula != null
     */
    public List<Prenotazione> getPrenotazioniNonConcluse(Aula aula) {
        return soloNonConcluse(filtraPerAula(aula));

    }

    /**
     * @brief Restituisce le prenotazioni non concluse di un docente.
     *
     * È usato da GestoreDocenti per verificare se un docente può essere
     * eliminato.
     *
     * @param[in] docente Il docente da controllare.
     *
     * @return Le prenotazioni future o in corso del docente rispetto
     * all'istante corrente, ordinate per inizio. Restituisce una lista vuota se
     * non esistono prenotazioni non concluse.
     *
     * @pre docente != null
     */
    public List<Prenotazione> getPrenotazioniNonConcluse(Docente docente) {
        return soloNonConcluse(filtraPerDocente(docente));

    }

    /**
     * @brief Cerca le aule libere in una fascia oraria di una data.
     *
     * Un'aula è libera se nessuna sua prenotazione si sovrappone, anche
     * parzialmente, all'intervallo che va da oraInizio a oraFine della data
     * indicata. Una prenotazione che termina esattamente a oraInizio, o che
     * inizia esattamente a oraFine, non rende l'aula occupata.
     *
     * @param[in] data Data della ricerca, anche passata.
     * @param[in] oraInizio Orario di inizio della fascia.
     * @param[in] oraFine Orario di fine della fascia.
     *
     * @return Le aule non eliminate libere nella fascia indicata. Restituisce
     * una lista vuota se nessuna aula risulta disponibile.
     *
     * @throws DatiNonValidiException Se un parametro è null o se oraFine non
     * segue oraInizio.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws DatiNonValidiException {
         if (data == null || oraInizio == null || oraFine == null) {
            throw new DatiNonValidiException(ERRORE_PARAMETRI_MANCANTI);
        }
        if (!oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException(ERRORE_FASCIA_ORARIA);
        }
        LocalDateTime inizio = LocalDateTime.of(data, oraInizio);
        LocalDateTime fine = LocalDateTime.of(data, oraFine);
        List<Aula> risultato = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            if (!aula.isEliminata() && isLibera(aula, inizio, fine)) {
                risultato.add(aula);
            }
        }
        return risultato;

    }

    /**
     * @brief Restituisce le aule selezionabili nel filtro per aula.
     *
     * @return Tutte le aule dell'archivio, comprese quelle eliminate conservate
     * nello storico. Restituisce una lista vuota se l'archivio non contiene
     * aule.
     */
    public List<Aula> getAulePerFiltro() {
         return new ArrayList<>(archivio.getAule());

    }

    /**
     * @brief Restituisce i docenti selezionabili nel filtro per docente.
     *
     * @return Tutti i docenti dell'archivio, compresi quelli eliminati
     * conservati nello storico , ordinati per cognome e nome con
     * CognomeNomeComparator. Restituisce una lista vuota se l'archivio non
     * contiene docenti.
     */
    public List<Docente> getDocentiPerFiltro() {
        List<Docente> risultato = new ArrayList<>(archivio.getDocenti());
        risultato.sort(new CognomeNomeComparator());
        return risultato;
    }
     /**
     * @brief Verifica se un'aula non ha prenotazioni sovrapposte a un
     * intervallo.
     *
     * Riusa filtraPerAula() e Prenotazione::siSovrappone, così la ricerca delle
     * disponibilità applica la stessa regola del controllo dei conflitti.
     *
     * @param[in] aula L'aula da controllare.
     * @param[in] inizio Inizio dell'intervallo.
     * @param[in] fine Fine dell'intervallo.
     *
     * @return true se nessuna prenotazione dell'aula si sovrappone
     * all'intervallo.
     */
    private boolean isLibera(Aula aula, LocalDateTime inizio, LocalDateTime fine) {
        for (Prenotazione p : filtraPerAula(aula)) {
            if (p.siSovrappone(inizio, fine)) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Tiene solo le prenotazioni future o in corso rispetto all'istante
     * corrente.
     *
     * @param[in] prenotazioni Le prenotazioni da filtrare, già ordinate.
     *
     * @return Le prenotazioni non concluse, nello stesso ordine.
     */
    private List<Prenotazione> soloNonConcluse(List<Prenotazione> prenotazioni) {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (p.getStato(adesso) != StatoPrenotazione.CONCLUSA) {
                risultato.add(p);
            }
        }
        return risultato;
    }
}



