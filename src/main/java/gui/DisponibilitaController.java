/**
 * @file DisponibilitaController.java
 * @brief Controller della scheda Aule disponibili.
 */
package gui;

import service.ConsultazionePrenotazioni;


/**
 * @brief Gestisce la ricerca delle aule disponibili e la prenotazione
 *        dell'aula scelta tra i risultati (BF4).
 */
public class DisponibilitaController {

    private final DisponibilitaView view;
    private final ConsultazionePrenotazioni consultazione;
    private final FormPrenotazioneController formController;

    /**
     * @brief Collega la vista ai service e registra le azioni dei pulsanti.
     * @param[in] view la vista delle aule disponibili
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @param[in] formController il controller del form di inserimento
     */
    public DisponibilitaController(DisponibilitaView view,
                                   ConsultazionePrenotazioni consultazione,
                                   FormPrenotazioneController formController) {
        this.view = view;
        this.consultazione = consultazione;
        this.formController = formController;
    }

    /**
     * @brief Cerca le aule libere con i criteri inseriti.
     *
     * Usa ConsultazionePrenotazioni.cercaAuleDisponibili con o senza
     * capienza minima, a seconda che il campo sia compilato. Se
     * ConsultazionePrenotazioni lancia DatiNonValidiException, il metodo
     * la cattura e mostra il messaggio all'utente tramite Avvisi.
     */
    private void cercaAuleDisponibili() {
    }

    /**
     * @brief Apre il form di inserimento con l'aula selezionata già scelta.
     *
     * Se la prenotazione viene inserita ripete la ricerca perché l'aula 
     * potrebbe non essere più disponibile.
     */
    private void prenotaAulaSelezionata() {
    }
    
}
