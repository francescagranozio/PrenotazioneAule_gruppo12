/**
 * @file FinestraPrincipaleController.java
 * @brief Controller della finestra principale.
 */
package gui;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import service.ConsultazionePrenotazioni;
import service.GestoreAule;
import service.GestoreDocenti;
import service.GestorePrenotazioni;

/**
 * @brief Controller di FinestraPrincipaleView.fxml: collega le schede ai
 * service e aggiorna la scheda selezionata.
 *
 * FinestraPrincipaleView.fxml include le quattro schede con fx:include:
 * FXMLLoader crea i loro controller e li inietta nei campi \@FXML di questa
 * classe. Quando l'utente apre una scheda, chiede al suo controller di
 * ricaricare i dati. Così, per esempio, un'aula appena inserita compare subito
 * nei filtri delle prenotazioni.
 */
public class FinestraPrincipaleController {

    /** Percorso del file FXML del form di prenotazione, tra le risorse. */
    private static final String VISTA_FORM = "/gui/FormPrenotazioneView.fxml";
    private static final String ERRORE_FORM = "Impossibile caricare il form di prenotazione";

    @FXML
    private TabPane tabPane;                                ///< contenitore delle quattro schede
    @FXML
    private Tab tabAule;                                    ///< scheda Aule
    @FXML
    private Tab tabDocenti;                                 ///< scheda Docenti
    @FXML
    private Tab tabPrenotazioni;                            ///< scheda Prenotazioni
    @FXML
    private Tab tabDisponibilita;                           ///< scheda Aule disponibili
    @FXML
    private AuleController auleController;                  ///< controller della scheda Aule
    @FXML
    private DocentiController docentiController;            ///< controller della scheda Docenti
    @FXML
    private PrenotazioniController prenotazioniController;  ///< controller della scheda Prenotazioni
    @FXML
    private DisponibilitaController disponibilitaController;///< controller della scheda Aule disponibili

    /**
     * @brief Configura la finestra dopo l'iniezione dei componenti.
     *
     * Chiamato da FXMLLoader: registra aggiornaScheda() come azione del cambio
     * di scheda in tabPane.
     */
    @FXML
    private void initialize() {
        tabPane.getSelectionModel().selectedItemProperty().addListener(
                (osservato, prima, scheda) -> aggiornaScheda(scheda));
    }

    /**
     * @brief Passa i service ai controller delle schede e al form.
     *
     * Come nel diagramma di sequenza SD05: 
     * - carica FormPrenotazioneView.fxml una sola volta e ne ottiene il controller; 
     * - chiama inizializza() sul form e sui controller delle quattro schede; 
     * - aggiorna la prima scheda (Aule).
     *
     * @param[in] gestoreAule il gestore delle aule
     * @param[in] gestoreDocenti il gestore dei docenti
     * @param[in] gestorePrenotazioni il gestore delle prenotazioni
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @param[in] orologio l'orologio condiviso con i service
     * @pre nessun parametro è null
     */
    public void inizializza(GestoreAule gestoreAule, GestoreDocenti gestoreDocenti,GestorePrenotazioni gestorePrenotazioni,
            ConsultazionePrenotazioni consultazione, Clock orologio) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORM));
        try {
            loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException(ERRORE_FORM, e);
        }
        FormPrenotazioneController form = loader.getController();
        form.inizializza(gestorePrenotazioni, gestoreAule, gestoreDocenti);

        auleController.inizializza(gestoreAule, consultazione);
        docentiController.inizializza(gestoreDocenti, consultazione);
        prenotazioniController.inizializza(consultazione, gestorePrenotazioni, form, orologio);
        disponibilitaController.inizializza(gestoreAule, consultazione, form);
        auleController.aggiorna();

    }

    /**
     * @brief Ricarica i dati della scheda appena selezionata.
     *
     * Riconosce la scheda confrontandola con i campi tabAule, tabDocenti,
     * tabPrenotazioni e tabDisponibilita, e chiama aggiorna() sul controller
     * corrispondente. La scheda Aule disponibili mantiene i criteri inseriti,
     * ma ricarica i risultati quando viene aperta.
     *
     * @param[in] scheda la scheda selezionata
     */
    private void aggiornaScheda(Tab scheda) {
        if (scheda == tabAule) {
            auleController.aggiorna();
        } else if (scheda == tabDocenti) {
            docentiController.aggiorna();
        } else if (scheda == tabPrenotazioni) {
            prenotazioniController.aggiorna();
        } else if (scheda == tabDisponibilita) {
            disponibilitaController.aggiorna();
        }
    }
}

