
/**
 * @file FormPrenotazioneController.java
 * @brief Controller del form di inserimento di una prenotazione.
 */

package gui;

import javafx.stage.Stage;
import model.Aula;
import service.GestoreAule;
import service.GestoreDocenti;
import service.GestorePrenotazioni;

/**
 * @brief Apre il form di inserimento e inoltra la prenotazione
 *        a GestorePrenotazioni.
 *
 * Il form si apre in una finestra separata e modale, dalla scheda
 * Prenotazioni  oppure dalla scheda Aule disponibili con
 * l'aula già scelta, GestoreAule e GestoreDocenti servono solo
 * a riempire le scelte con aule e docenti non eliminati.
 */
public class FormPrenotazioneController {
    
    private final FormPrenotazioneView view;
    private final GestorePrenotazioni gestore;
    private final GestoreAule gestoreAule;
    private final GestoreDocenti gestoreDocenti;
    private Stage finestra;
    private boolean prenotazioneInserita;

    /**
     * @brief Collega la vista ai service e registra le azioni dei pulsanti.
     * @param[in] view la vista del form
     * @param[in] gestore il gestore delle prenotazioni
     * @param[in] gestoreAule il gestore delle aule, per le aule selezionabili
     * @param[in] gestoreDocenti il gestore dei docenti, per i docenti selezionabili
     */
    public FormPrenotazioneController(FormPrenotazioneView view, GestorePrenotazioni gestore,GestoreAule gestoreAule,GestoreDocenti gestoreDocenti) {
        this.view = view;
        this.gestore = gestore;
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
        
    }

    /**
     * @brief Mostra il form in una finestra modale e attende che venga chiusa.
     *
     * Prima di mostrarlo svuota i campi e ricarica aule e docenti
     * (getAule, getDocentiOrdinati).
     *
     * @param[in] aulaPreselezionata l'aula da proporre, oppure null
     * @return true se è stata inserita una prenotazione, così il
     *         chiamante sa se deve aggiornare la sua lista
     */
    public boolean apri(Aula aulaPreselezionata) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Crea la prenotazione con i dati del form e la inoltra al gestore.
     *
     * Chiama inserisciSingola oppure inserisciRicorrente in base alla
     * scelta della ricorrenza. In caso di SovrapposizioneException
     * mostra le prenotazioni in conflitto indicando se il conflitto
     * riguarda l'aula, il docente o entrambi (IU4.5), usando
     * getConflittiAula e getConflittiDocente, e lascia il form aperto.
     * In caso di successo chiude la finestra.
     */
    private void confermaPrenotazione() {
    }

    /**
     * @brief Chiude il form senza salvare.
     */
    private void annulla() {
    }
}
