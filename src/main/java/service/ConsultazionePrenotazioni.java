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

    private Archivio archivio;
    private Clock orologio;

    /**
     * @brief Crea il servizio di consultazione.
     *
     * @param[in] archivio Archivio da consultare.
     * @param[in] orologio Orologio da cui leggere l'istante corrente.
     *
     * @pre archivio != null e orologio != null
     */
    public ConsultazionePrenotazioni(Archivio archivio, Clock orologio) {
    }

    /**
     * @brief Restituisce tutte le prenotazioni dell'archivio in ordine
     * cronologico crescente di inizio.
     *
     * @return Tutte le prenotazioni, ordinate per data e ora di inizio.
     * Restituisce una lista vuota se non esistono prenotazioni.
     */
    public List<Prenotazione> getPrenotazioniOrdinate() {
        throw new UnsupportedOperationException("Not supported yet.");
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
        throw new UnsupportedOperationException("Not supported yet.");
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
        throw new UnsupportedOperationException("Not supported yet.");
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
        throw new UnsupportedOperationException("Not supported yet.");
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
        throw new UnsupportedOperationException("Not supported yet.");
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
        throw new UnsupportedOperationException("Not supported yet.");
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
     * una lista vuota se nessuna aula risulta disponibile
     *
     * @throws DatiNonValidiException Se un parametro è null o se oraFine non
     * segue oraInizio.
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce le aule selezionabili nel filtro per aula.
     *
     * @return Tutte le aule dell'archivio, comprese quelle eliminate conservate
     * nello storico.Restituisce una lista vuota se l'archivio non contiene
     * aule.
     */
    public List<Aula> getAulePerFiltro() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce i docenti selezionabili nel filtro per docente.
     *
     * @return Tutti i docenti dell'archivio, compresi quelli eliminati
     * conservati nello storico.Restituisce una lista vuota se l'archivio non
     * contiene docenti.
     */
    public List<Docente> getDocentiPerFiltro() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
