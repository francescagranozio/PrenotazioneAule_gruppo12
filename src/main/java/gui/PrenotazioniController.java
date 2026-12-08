/**
 * @file PrenotazioniController.java
 * @brief Controller della scheda Prenotazioni.
 */
package gui;

import java.time.Clock;
import service.ConsultazionePrenotazioni;
import service.GestorePrenotazioni;

/**
 * @brief Gestisce lista, filtri, inserimento e cancellazione  *        delle prenotazioni.
 *
 * Usa ConsultazionePrenotazioni per la lista e i filtri,
 * GestorePrenotazioni per le cancellazioni e FormPrenotazioneController
 * per aprire il form di inserimento.
 *
 * L'istante corrente si legge dal Clock ricevuto nel costruttore
 * (LocalDateTime.now(orologio)), mai con LocalDateTime.now(), come nei
 * service. Il controller lo calcola a ogni ricaricamento della lista e
 * lo passa alla vista, che lo usa per la colonna Stato e per abilitare
 * i comandi di cancellazione.
 */
public class PrenotazioniController {
     private final PrenotazioniView view;
    private final ConsultazionePrenotazioni consultazione;
    private final GestorePrenotazioni gestore;
    private final FormPrenotazioneController formController;
    private final Clock orologio;

    /**
     * @brief Collega la vista ai service e registra le azioni di filtri e pulsanti.
     * @param[in] view la vista delle prenotazioni
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @param[in] gestore il gestore delle prenotazioni, usato per le cancellazioni
     * @param[in] formController il controller del form di inserimento
     * @param[in] orologio l'orologio da cui leggere l'istante corrente,
     *            lo stesso passato ai service
     */
    public PrenotazioniController(PrenotazioniView view,ConsultazionePrenotazioni consultazione,GestorePrenotazioni gestore,FormPrenotazioneController formController,Clock orologio) {
        this.view = view;
        this.consultazione = consultazione;
        this.gestore = gestore;
        this.formController = formController;
        this.orologio = orologio;
    }

    /**
     * @brief Ricarica le voci dei filtri e la lista, mantenendo il filtro attivo.
     *
     * Le voci dei filtri comprendono anche aule e docenti eliminati
     * (getAulePerFiltro, getDocentiPerFiltro), che la vista contrassegna
     * come eliminati .La lista viene passata alla vista
     * con l'istante corrente letto dall'orologio.
     */
    public void aggiorna() {
    }

    /**
     * @brief Mostra solo le prenotazioni dell'aula scelta e azzera il filtro per docente.
     */
    private void filtraPerAula() {
    }

    /**
     * @brief Mostra solo le prenotazioni del docente scelto e azzera il filtro per aula.
     */
    private void filtraPerDocente() {
    }

    /**
     * @brief Rimuove i filtri e mostra tutte le prenotazioni ordinate per data e ora.
     */
    private void rimuoviFiltri() {
    }

    /**
     * @brief Apre il form di inserimento e, se la prenotazione viene
     *        inserita, aggiorna la lista.
     */
    private void nuovaPrenotazione() {
    }

    /**
     * @brief Cancella la prenotazione selezionata, dopo la conferma dell'utente.
     */
    private void cancellaPrenotazione() {
    }

    /**
     * @brief Cancella le occorrenze future della serie selezionata.
     *
     * Prima chiede conferma indicando quante occorrenze verranno
     * cancellate (getOccorrenzeFuture), poi mostra quante sono state
     * cancellate veramente(valore restituito da cancellaOccorrenzeFuture).
     */
    private void cancellaSerie() {
    }
}
