/**
 * @file AuleController.java
 * @brief Controller della scheda Aule.
 */
package gui;

import service.ConsultazionePrenotazioni;
import service.GestoreAule;

/**
 * @brief Gestisce gli eventi della vista delle aule e inoltra le richieste a GestoreAule.
 *
 * Usa ConsultazionePrenotazioni per conoscere le prenotazioni non
 * concluse di un'aula. servono per chiedere conferma prima di una
 * modifica e per mostrare le prenotazioni che bloccano
 * l'eliminazione . Gli errori segnalati dai service con
 * un'eccezione sono mostrati tramite Avvisi.
 */
public class AuleController {
    
    private final AuleView view;
    private final GestoreAule gestore;
    private final ConsultazionePrenotazioni consultazione;

    /**
     * @brief Collega la vista ai service e registra le azioni dei pulsanti.
     * @param[in] view la vista delle aule
     * @param[in] gestore il gestore delle aule
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     */
    public AuleController(AuleView view, GestoreAule gestore,
                          ConsultazionePrenotazioni consultazione) {
        this.view = view;
        this.gestore = gestore;
        this.consultazione = consultazione;
    }

    /**
     * @brief Ricarica la lista completa delle aule dal gestore.
     */
    public void aggiorna() {
       
    }

    /**
     * @brief Cerca le aule con il criterio e il valore scelti nella vista.
     */
    private void cercaAule() {  
    }

    /**
     * @brief Svuota la ricerca e mostra di nuovo tutte le aule.
     */
    private void mostraTutte() {
        
    }

    /**
     * @brief Inserisce una nuova aula con i dati del form.
     */
    private void inserisciAula() {}

    /**
     * @brief Modifica l'aula selezionata con i dati del form.
     *
     * Se l'aula ha prenotazioni non concluse
     * (consultazione.getPrenotazioniNonConcluse), chiede prima
     * conferma all'utente, come richiesto dalla precondizione di
     * GestoreAule.modifica.
     */
    private void modificaAula() {
    }

    
    /**
     * @brief Elimina l'aula selezionata, se non ha prenotazioni non concluse.
     *
     * Ordine dei passi come nel diagramma di sequenza n3  :
     * - chiede a consultazione.getPrenotazioniNonConcluse(aula) le
     *    prenotazioni che bloccano l'eliminazione;
     * -se la lista non è vuota, le mostra e si ferma;
     * - se è vuota, chiede conferma all'utente;
     * -  dopo la conferma chiama gestore.elimina.
     */
    private void eliminaAula() {
        
    }

    /**
     * @brief Esce dall'inserimento o dalla modifica senza salvare.
     */
    private void annulla() {
    }
    
}
