/**
 * @file DisponibilitaController.java
 * @brief Controller della scheda Aule disponibili.
 */
package gui;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Aula;
import service.ConsultazionePrenotazioni;

/**
 * @brief Controller della schermata DisponibilitaView.fxml: gestisce la ricerca
 * delle aule disponibili e la prenotazione dell'aula scelta tra i risultati.
 */
public class DisponibilitaController {

    @FXML
    private DatePicker dpData;                     ///< data della ricerca
    @FXML
    private TextField tfdOraInizio;                ///< ora di inizio (hh:mm)
    @FXML
    private TextField tfdOraFine;                  ///< ora di fine (hh:mm)
    @FXML
    private TextField tfdCapienzaMinima;           ///< capienza minima, facoltativa
    @FXML
    private TableView<Aula> tblAuleDisponibili;    ///< risultati della ricerca
    @FXML
    private TableColumn<Aula, String> colCodice;     ///< colonna Codice
    @FXML
    private TableColumn<Aula, String> colNome;       ///< colonna Nome
    @FXML
    private TableColumn<Aula, String> colEdificio;   ///< colonna Edificio
    @FXML
    private TableColumn<Aula, Integer> colPiano;     ///< colonna Piano
    @FXML
    private TableColumn<Aula, Integer> colCapienza;  ///< colonna Capienza
    @FXML
    private Button btnCerca;                       ///< pulsante Cerca
    @FXML
    private Button btnPrenota;                     ///< pulsante Prenota

    private ConsultazionePrenotazioni consultazione; ///< consultazione delle prenotazioni
    private FormPrenotazioneController formController; ///< form di inserimento condiviso

    /**
     * @brief Riceve il servizio di consultazione e il form di inserimento.
     *
     * Chiamato da FinestraPrincipaleController.inizializza().
     *
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @param[in] formController il controller del form di inserimento
     * @pre consultazione != null e formController != null
     */
    public void inizializza(ConsultazionePrenotazioni consultazione,
            FormPrenotazioneController formController) {
        this.consultazione = consultazione;
        this.formController = formController;
    }

    /**
     * @brief Configura la schermata dopo l'iniezione dei componenti.
     *
     * Chiamato da FXMLLoader. Le colonne di tblAuleDisponibili sono dichiarate
     * nel file FXML; qui si imposta con setCellValueFactory quale dato
     * dell'aula mostra ciascuna. Abilita btnCerca solo quando data, ora di
     * inizio e ora di fine sono compilate, perché sono parametri obbligatori
     * della ricerca, e btnPrenota solo quando un'aula è selezionata.
     */
    @FXML
    private void initialize() {
    }

    /**
     * @brief Cerca le aule libere con i criteri inseriti (SD04).
     *
     * Converte gli orari dal formato hh:mm e, se non sono validi, lo segnala
     * con Avvisi.mostraErrore. Usa
     * ConsultazionePrenotazioni.cercaAuleDisponibili con o senza capienza
     * minima, a seconda che il campo sia compilato. Se
     * ConsultazionePrenotazioni lancia DatiNonValidiException, mostra il
     * messaggio all'utente tramite Avvisi.
     */
    @FXML
    private void cercaAuleDisponibili() {
    }

    /**
     * @brief Apre il form di inserimento con l'aula selezionata già scelta.
     *
     * Se la prenotazione viene inserita ripete la ricerca perché l'aula
     * potrebbe non essere più disponibile.
     */
    @FXML
    private void prenotaAulaSelezionata() {
    }

    /**
     * @brief Mostra in tblAuleDisponibili le aule trovate.
     * @param[in] aule le aule da mostrare
     */
    private void mostraAule(List<Aula> aule) {
    }

}
