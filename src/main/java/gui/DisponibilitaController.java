/**
 * @file DisponibilitaController.java
 * @brief Controller della scheda Aule disponibili.
 */
package gui;

import java.time.LocalTime;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Aula;
import service.ConsultazionePrenotazioni;
import service.DatiNonValidiException;
import service.GestoreAule;

/**
 * @brief Controller della schermata DisponibilitaView.fxml: gestisce la ricerca
 * delle aule disponibili e la prenotazione dell'aula scelta tra i risultati.
 */
public class DisponibilitaController {
    
    private static final String ERRORE_ORARI
            = "Seleziona un'ora di inizio e un'ora di fine valide.";
    private static final String ERRORE_CAPIENZA_MINIMA = "La capienza minima deve essere un numero intero positivo.";
    private static final String ERRORE_AULA_NON_DISPONIBILE
            = "L'aula selezionata non è più disponibile. La ricerca è stata aggiornata.";
    private static final String NESSUN_RISULTATO = "Nessuna aula è disponibile con i criteri indicati.";

    @FXML
    private DatePicker dpData;                     ///< data della ricerca
    @FXML
    private ComboBox<String> cmbOraInizio;         ///< ora di inizio (hh)
    @FXML
    private ComboBox<String> cmbMinutiInizio;      ///< minuti di inizio (mm)
    @FXML
    private ComboBox<String> cmbOraFine;           ///< ora di fine (hh)
    @FXML
    private ComboBox<String> cmbMinutiFine;        ///< minuti di fine (mm)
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

    private GestoreAule gestoreAule; ///< archivio corrente delle aule
    private ConsultazionePrenotazioni consultazione; ///< consultazione delle prenotazioni
    private FormPrenotazioneController formController; ///< form di inserimento condiviso

    /**
     * @brief Riceve il gestore delle aule, il servizio di consultazione e il
     * form di inserimento.
     *
     * Chiamato da FinestraPrincipaleController.inizializza().
     *
     * @param[in] gestoreAule il gestore delle aule correnti
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @param[in] formController il controller del form di inserimento
     * @pre nessun parametro è null
     */
    public void inizializza(GestoreAule gestoreAule, ConsultazionePrenotazioni consultazione,
            FormPrenotazioneController formController) {
        this.gestoreAule = gestoreAule;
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
        List<String> ore = SelettoreOrario.ore();
        List<String> minuti = SelettoreOrario.minuti();
        cmbOraInizio.setItems(FXCollections.observableArrayList(ore));
        cmbMinutiInizio.setItems(FXCollections.observableArrayList(minuti));
        cmbOraFine.setItems(FXCollections.observableArrayList(ore));
        cmbMinutiFine.setItems(FXCollections.observableArrayList(minuti));
        SelettoreOrario.configura(cmbOraInizio);
        SelettoreOrario.configura(cmbMinutiInizio);
        SelettoreOrario.configura(cmbOraFine);
        SelettoreOrario.configura(cmbMinutiFine);

        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        btnCerca.disableProperty().bind(dpData.valueProperty().isNull()
                .or(cmbOraInizio.valueProperty().isNull())
                .or(cmbMinutiInizio.valueProperty().isNull())
                .or(cmbOraFine.valueProperty().isNull())
                .or(cmbMinutiFine.valueProperty().isNull()));
        btnPrenota.disableProperty().bind(tblAuleDisponibili.getSelectionModel().selectedItemProperty().isNull());
    }

    /**
     * @brief Cerca le aule libere con i criteri inseriti (SD04).
     *
     * Converte i valori selezionati nel formato hh:mm e, se non sono validi,
     * lo segnala con Avvisi.mostraErrore. Usa
     * ConsultazionePrenotazioni.cercaAuleDisponibili con o senza capienza
     * minima, a seconda che il campo sia compilato. Se
     * ConsultazionePrenotazioni lancia DatiNonValidiException, mostra il
     * messaggio all'utente tramite Avvisi.
     */
    @FXML
    private void cercaAuleDisponibili() {
        cercaAuleDisponibili(true);
    }

    /**
     * @brief Esegue la ricerca con i criteri inseriti nella schermata.
     *
     * Usato sia dal pulsante Cerca sia da aggiorna(): solo nel primo caso,
     * se non ci sono risultati, lo segnala con Avvisi.mostraInfo.
     *
     * @param[in] avvisaSeVuota true se va mostrato l'avviso quando nessuna
     * aula è disponibile
     */
    private void cercaAuleDisponibili(boolean avvisaSeVuota) {
        LocalTime oraInizio;
        LocalTime oraFine;
        try {
            oraInizio = LocalTime.of(Integer.parseInt(cmbOraInizio.getValue()),
                    Integer.parseInt(cmbMinutiInizio.getValue()));
            oraFine = LocalTime.of(Integer.parseInt(cmbOraFine.getValue()),
                    Integer.parseInt(cmbMinutiFine.getValue()));
        } catch (RuntimeException e) {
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
        if (avvisaSeVuota && aule.isEmpty()) {
            Avvisi.mostraInfo(NESSUN_RISULTATO);
        }
    }

    /**
     * @brief Apre il form di inserimento con l'aula selezionata già scelta.
     *
     * Se l'aula non è più nell'archivio, perché eliminata dopo la ricerca,
     * mostra un errore e aggiorna i risultati senza aprire il form. Se la
     * prenotazione viene inserita ripete la ricerca perché l'aula potrebbe
     * non essere più disponibile.
     */
    @FXML
    private void prenotaAulaSelezionata() {
        Aula aula = tblAuleDisponibili.getSelectionModel().getSelectedItem();
        if (gestoreAule.getAule().indexOf(aula) < 0) {
            Avvisi.mostraErrore(ERRORE_AULA_NON_DISPONIBILE);
            aggiorna();
            return;
        }
        if (formController.apri(aula)) {
            cercaAuleDisponibili();
        }
    }

    /**
     * @brief Aggiorna i risultati usando i criteri correnti.
     *
     * Chiamato da FinestraPrincipaleController quando l'utente apre la scheda.
     * Se i criteri obbligatori non sono ancora compilati, svuota i risultati
     * senza mostrare un errore: la ricerca verrà eseguita quando l'utente
     * premerà Cerca.
     */
    public void aggiorna() {
        if (dpData.getValue() == null || cmbOraInizio.getValue() == null
                || cmbMinutiInizio.getValue() == null || cmbOraFine.getValue() == null
                || cmbMinutiFine.getValue() == null) {
            mostraAule(FXCollections.observableArrayList());
            return;
        }
        cercaAuleDisponibili(false);
    }

    /**
     * @brief Mostra in tblAuleDisponibili le aule trovate.
     * @param[in] aule le aule da mostrare
     */
    private void mostraAule(List<Aula> aule) {
        tblAuleDisponibili.setItems(FXCollections.observableArrayList(aule));
    }

}
