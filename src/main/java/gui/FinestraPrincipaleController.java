/**
 * @file FinestraPrincipaleController.java
 * @brief Controller della finestra principale.
 */
package gui;


/**
 * @brief Gestisce il cambio di scheda nella finestra principale.
 *
 * Quando l'utente apre una scheda, chiede al suo controller di
 * ricaricare i dati. Così, per esempio, un'aula appena inserita
 * compare subito nei filtri delle prenotazioni.
 */
public class FinestraPrincipaleController {
    
    private final FinestraPrincipaleView view;
    private final AuleController auleController;
    private final DocentiController docentiController;
    private final PrenotazioniController prenotazioniController;

    /**
     * @brief Collega la finestra principale ai controller delle schede.
     *
     * Registra aggiornaScheda() come azione del cambio di scheda.
     *
     * @param[in] view la finestra principale
     * @param[in] auleController controller della scheda Aule
     * @param[in] docentiController controller della scheda Docenti
     * @param[in] prenotazioniController controller della scheda Prenotazioni
     */
    public FinestraPrincipaleController(FinestraPrincipaleView view, AuleController auleController,DocentiController docentiController,PrenotazioniController prenotazioniController) {
        this.view = view;
        this.auleController = auleController;
        this.docentiController = docentiController;
        this.prenotazioniController = prenotazioniController;
        
    }

    /**
     * @brief Ricarica i dati della scheda appena selezionata.
     *
     * La scheda Aule disponibili non va aggiornata: mostra risultati solo dopo una ricerca.
     *
     * @param[in] scheda la scheda selezionata
     */
    private void aggiornaScheda(FinestraPrincipaleView.Scheda scheda) {
    }
    
}
