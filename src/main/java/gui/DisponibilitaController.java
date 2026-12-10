/**
 * @file DisponibilitaController.java
 * @brief Controller della scheda Aule disponibili.
 */
package gui;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Aula;
import service.ConsultazionePrenotazioni;
import service.DatiNonValidiException;

/**
 * @brief Controller della schermata DisponibilitaView.fxml: gestisce la ricerca
 * delle aule disponibili e la prenotazione dell'aula scelta tra i risultati.
 */
public class DisponibilitaController {
    
    private static final String ERRORE_ORARI
            = "Ora di inizio e ora di fine vanno scritte nel formato hh:mm, ad esempio 09:30.";
    private static final String ERRORE_CAPIENZA_MINIMA = "La capienza minima deve essere un numero intero positivo.";
    private static final String NESSUN_RISULTATO = "Nessuna aula è disponibile con i criteri indicati.";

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
    public void inizializza(ConsultazionePrenotazioni consultazione,FormPrenotazioneController formController) {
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
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        btnCerca.disableProperty().bind(dpData.valueProperty().isNull()
                .or(tfdOraInizio.textProperty().isEmpty())
                .or(tfdOraFine.textProperty().isEmpty()));
        btnPrenota.disableProperty().bind(tblAuleDisponibili.getSelectionModel().selectedItemProperty().isNull());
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
        LocalTime oraInizio;
        LocalTime oraFine;
        try {
            oraInizio = LocalTime.parse(tfdOraInizio.getText().trim());
            oraFine = LocalTime.parse(tfdOraFine.getText().trim());
        } catch (DateTimeParseException e) {
            Avvisi.mostraErrore(ERRORE_ORARI);
            return;
        }
        String capienza = tfdCapienzaMinima.getText().trim();
        List<Aula> aule;
        try {
            if (capienza.isEmpty()) {
                aule = consultazione.cercaAuleDisponibili(dpData.getValue(), oraInizio, oraFine);
            } else {
                aule = consultazione.cercaAuleDisponibili(dpData.getValue(), oraInizio, oraFine,
                        Integer.parseInt(capienza));
            }
        } catch (NumberFormatException e) {
            Avvisi.mostraErrore(ERRORE_CAPIENZA_MINIMA);
            return;
        } catch (DatiNonValidiException e) {
            Avvisi.mostraErrore(e.getMessage());
            return;
        }
        mostraAule(aule);
        if (aule.isEmpty()) {
            Avvisi.mostraInfo(NESSUN_RISULTATO);
        }
    }

    /**
     * @brief Apre il form di inserimento con l'aula selezionata già scelta.
     *
     * Se la prenotazione viene inserita ripete la ricerca perché l'aula
     * potrebbe non essere più disponibile.
     */
    @FXML
    private void prenotaAulaSelezionata() {
        
        Aula aula = tblAuleDisponibili.getSelectionModel().getSelectedItem();
        if (formController.apri(aula)) {
            cercaAuleDisponibili();
        }
    }

    /**
     * @brief Mostra in tblAuleDisponibili le aule trovate.
     * @param[in] aule le aule da mostrare
     */
    private void mostraAule(List<Aula> aule) {
        tblAuleDisponibili.setItems(FXCollections.observableArrayList(aule));
    }

}
