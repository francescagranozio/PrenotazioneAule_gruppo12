/**
 * @file DocentiController.java
 * @brief Controller della scheda Docenti.
 */
package gui;

import service.ConsultazionePrenotazioni;
import service.GestoreDocenti;


/**
 * @brief Gestisce gli eventi della vista dei docenti e inoltra
 *        le richieste a GestoreDocenti.
 *
 * Usa ConsultazionePrenotazioni per conoscere le prenotazioni non
 * concluse di un docente, che bloccano l'eliminazione e vanno
 * mostrate all'utente.
 * Gli errori segnalati dai service con un'eccezione sono mostrati
 * tramite Avvisi.
 */
public class DocentiController {
    
    
    private final DocentiView view;
    private final GestoreDocenti gestore;
    private final ConsultazionePrenotazioni consultazione;

    /**
     * @brief Collega la vista ai service e registra le azioni dei pulsanti.
     * @param[in] view la vista dei docenti
     * @param[in] gestore il gestore dei docenti
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     */
    public DocentiController(DocentiView view, GestoreDocenti gestore,ConsultazionePrenotazioni consultazione) {
        this.view = view;
        this.gestore = gestore;
        this.consultazione = consultazione;
        // da completare: view.setOnCerca(e -> cercaDocenti()); e così via per gli altri pulsanti
    }

    /**
     * @brief Ricarica la lista dei docenti, ordinata per cognome e nome.
     */
    public void aggiorna() {
    }

    /**
     * @brief Cerca i docenti con il criterio e il valore scelti nella vista.
     */
    private void cercaDocenti() {
    }

    /**
     * @brief Svuota la ricerca e mostra di nuovo tutti i docenti.
     */
    private void mostraTutti() {
    }

    /**
     * @brief Inserisce un nuovo docente con i dati del form.
     */
    private void inserisciDocente() {
    }

    /**
     * @brief Modifica il docente selezionato con i dati del form.
     */
    private void modificaDocente() {    }

    /**
     * @brief Elimina il docente selezionato, se non ha prenotazioni non concluse.
     *
     * Ordine dei passi:
     * - chiede a consultazione.getPrenotazioniNonConcluse(docente) le
     *   prenotazioni che bloccano l'eliminazione;
     * - se la lista non è vuota, le mostra e si ferma;
     * - se è vuota, chiede conferma all'utente;
     * - solo dopo la conferma chiama gestore.elimina.
     */
    private void eliminaDocente() {}

    /**
     * @brief Esce dall'inserimento o dalla modifica senza salvare.
     */
    private void annulla() {
    }
    
}
