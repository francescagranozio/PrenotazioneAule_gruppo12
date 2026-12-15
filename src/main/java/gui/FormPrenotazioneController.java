/**
 * @file FormPrenotazioneController.java
 * @brief Controller del form di inserimento di una prenotazione.
 */
package gui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Aula;
import model.Docente;
import model.Prenotazione;
import model.SerieRicorrente;
import model.TipoAttivita;
import persistence.PersistenzaException;
import service.DatiNonValidiException;
import service.GestoreAule;
import service.GestoreDocenti;
import service.GestorePrenotazioni;
import service.OperazioneNonConsentitaException;
import service.SovrapposizioneException;

/**
 * @brief Controller della schermata FormPrenotazioneView.fxml: apre il form di
 * inserimento e inoltra la prenotazione a GestorePrenotazioni.
 *
 * Il form si apre in una finestra separata e modale, dalla scheda Prenotazioni
 * oppure dalla scheda Aule disponibili con l'aula già scelta. Il file FXML
 * viene caricato una sola volta e lo stesso controller è condiviso dalle due
 * schede. GestoreAule e GestoreDocenti servono solo a riempire le scelte con
 * aule e docenti non eliminati.
 */
public class FormPrenotazioneController {

    private static final String TITOLO = "Nuova prenotazione";
    private static final String ERRORE_DATA = "Campo obbligatorio non compilato: data di inizio.";
    private static final String ERRORE_DATA_FINE = "Campo obbligatorio non compilato: data di fine.";
    private static final String ERRORE_ORARI
            = "Seleziona un'ora di inizio e un'ora di fine valide.";
    private static final String ERRORE_SALVATAGGIO = "Salvataggio non riuscito, l'operazione è stata annullata.\n";
    private static final String CONFLITTO_AULA_E_DOCENTE = "Conflitto con l'aula e con il docente:";
    private static final String CONFLITTO_AULA = "Conflitto con l'aula:";
    private static final String CONFLITTO_DOCENTE = "Conflitto con il docente:";

    @FXML
    private VBox root;                        ///< radice del form, messa nella finestra modale
    @FXML
    private ComboBox<Aula> cmbAula;           ///< scelta dell'aula
    @FXML
    private ComboBox<Docente> cmbDocente;     ///< scelta del docente
    @FXML
    private ComboBox<TipoAttivita> cmbTipo;   ///< scelta del tipo di attività
    @FXML
    private TextField tfdDenominazione;       ///< denominazione dell'attività
    @FXML
    private DatePicker dpData;                ///< data di inizio della prenotazione
    @FXML
    private ComboBox<String> cmbOraInizio;    ///< ora di inizio (hh)
    @FXML
    private ComboBox<String> cmbMinutiInizio; ///< minuti di inizio (mm)
    @FXML
    private ComboBox<String> cmbOraFine;      ///< ora di fine (hh)
    @FXML
    private ComboBox<String> cmbMinutiFine;   ///< minuti di fine (mm)
    @FXML
    private DatePicker dpDataFine;            ///< data di fine, di solito uguale a quella di inizio
    @FXML
    private CheckBox chkRicorrente;           ///< attiva la ricorrenza settimanale
    @FXML
    private DatePicker dpDataTermine;         ///< data di termine della ricorrenza
    @FXML
    private Button btnConferma;               ///< pulsante Conferma

    private GestorePrenotazioni gestore; ///< gestore delle prenotazioni
    private GestoreAule gestoreAule; ///< per le aule selezionabili
    private GestoreDocenti gestoreDocenti; ///< per i docenti selezionabili
    private Stage finestra;                ///< finestra modale del form, creata una sola volta
    private boolean prenotazioneInserita;  ///< true se l'ultima apertura ha inserito una prenotazione

    /**
     * @brief Riceve i service usati dal form.
     *
     * Chiamato da FinestraPrincipaleController.inizializza() dopo aver caricato
     * FormPrenotazioneView.fxml.
     *
     * @param[in] gestore il gestore delle prenotazioni
     * @param[in] gestoreAule il gestore delle aule, per le aule selezionabili
     * @param[in] gestoreDocenti il gestore dei docenti, per i docenti
     * selezionabili
     * @pre nessun parametro è null
     */
    public void inizializza(GestorePrenotazioni gestore, GestoreAule gestoreAule,
            GestoreDocenti gestoreDocenti) {
        this.gestore = gestore;
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
    }

    /**
     * @brief Configura il form dopo l'iniezione dei componenti.
     *
     * Chiamato da FXMLLoader: riempie cmbTipo con i valori di TipoAttivita,
     * abilita dpDataTermine solo quando chkRicorrente è selezionato e imposta
     * btnConferma come pulsante predefinito (setDefaultButton), così il tasto
     * Invio conferma la prenotazione.
     *
     * Quando l'utente sceglie la data di inizio, la stessa data viene proposta
     * come data di fine, a meno che l'utente non ne abbia già scelta un'altra:
     * di solito una prenotazione finisce nello stesso giorno, ma può durare
     * anche più giorni.
     */
    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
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
        dpData.valueProperty().addListener((osservato, prima, data) -> {
            if (dpDataFine.getValue() == null || dpDataFine.getValue().equals(prima)) {
                dpDataFine.setValue(data);
            }
        });
        dpDataTermine.disableProperty().bind(chkRicorrente.selectedProperty().not());
        btnConferma.setDefaultButton(true);
    }

    /**
     * @brief Mostra il form in una finestra modale e attende che venga chiusa.
     *
     * Prima di mostrarlo svuota i campi e ricarica aule e docenti (getAule,
     * getDocentiOrdinati).
     *
     * @param[in] aulaPreselezionata l'aula da proporre, oppure null
     * @return true se è stata inserita una prenotazione, così il chiamante sa
     * se deve aggiornare la sua lista
     */
    public boolean apri(Aula aulaPreselezionata) {
        if (finestra == null) {
            finestra = new Stage();
            finestra.initModality(Modality.APPLICATION_MODAL);
            finestra.setTitle(TITOLO);
            finestra.setScene(new Scene(root));
        }
        svuota();
        List<Aula> aule = gestoreAule.getAule();
        cmbAula.setItems(FXCollections.observableArrayList(aule));
        cmbDocente.setItems(FXCollections.observableArrayList(gestoreDocenti.getDocentiOrdinati()));
        // Si preseleziona l'aula dell'archivio con lo stesso codice: se l'aula
        // ricevuta è stata rimossa o eliminata, nessuna aula viene preselezionata.
        int indice = aule.indexOf(aulaPreselezionata);
        cmbAula.setValue(indice >= 0 ? aule.get(indice) : null);
        prenotazioneInserita = false;
        finestra.showAndWait();
        return prenotazioneInserita;
    }

    /**
     * @brief Crea la prenotazione con i dati del form e la inoltra al gestore.
     *
     * L'inizio è dato da dpData e dai selettori dell'orario, la fine da dpDataFine
     * e dai selettori dell'orario. Chiama inserisciSingola oppure inserisciRicorrente in base a
     * chkRicorrente. In caso di SovrapposizioneException mostra le prenotazioni
     * in conflitto indicando se il conflitto riguarda l'aula, il docente o
     * entrambi, usando getConflittiAula e getConflittiDocente, e lascia il form
     * aperto. In caso di successo chiude la finestra.
     */
    @FXML
    private void confermaPrenotazione() {
        LocalDate data = dpData.getValue();
        LocalDate dataFine = dpDataFine.getValue();
        LocalTime oraInizio;
        LocalTime oraFine;
        if (data == null) {
            Avvisi.mostraErrore(ERRORE_DATA);
            return;
        }
        if (dataFine == null) {
            Avvisi.mostraErrore(ERRORE_DATA_FINE);
            return;
        }
        try {
            oraInizio = LocalTime.of(Integer.parseInt(cmbOraInizio.getValue()),
                    Integer.parseInt(cmbMinutiInizio.getValue()));
            oraFine = LocalTime.of(Integer.parseInt(cmbOraFine.getValue()),
                    Integer.parseInt(cmbMinutiFine.getValue()));
        } catch (RuntimeException e) {
            Avvisi.mostraErrore(ERRORE_ORARI);
            return;
        }
        Prenotazione p = new Prenotazione(cmbAula.getValue(), cmbDocente.getValue(), cmbTipo.getValue(),
                tfdDenominazione.getText().trim(), LocalDateTime.of(data, oraInizio), LocalDateTime.of(dataFine, oraFine));
        try {
            if (chkRicorrente.isSelected()) {
                gestore.inserisciRicorrente(p, dpDataTermine.getValue());
            } else {
                gestore.inserisciSingola(p);
            }
            prenotazioneInserita = true;
            finestra.close();
        } catch (SovrapposizioneException e) {
            Avvisi.mostraErrore(descriviConflitti(e));
        } catch (DatiNonValidiException | OperazioneNonConsentitaException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }
    }

    /**
     * @brief Chiude il form senza salvare.
     */
    @FXML
    private void annulla() {
        finestra.close();
    }

    /**
     * @brief Svuota tutti i campi del form.
     */
    private void svuota() {
        cmbAula.setValue(null);
        cmbDocente.setValue(null);
        cmbTipo.setValue(null);
        tfdDenominazione.clear();
        dpData.setValue(null);
        cmbOraInizio.setValue(null);
        cmbMinutiInizio.setValue(null);
        cmbOraFine.setValue(null);
        cmbMinutiFine.setValue(null);
        dpDataFine.setValue(null);
        chkRicorrente.setSelected(false);
        dpDataTermine.setValue(null);
    }

    /**
     * @brief Descrive i conflitti di una prenotazione rifiutata.
     *
     * Divide le prenotazioni in conflitto in tre gruppi: quelle che occupano
     * sia l'aula sia il docente, quelle che occupano solo l'aula e quelle che
     * occupano solo il docente.
     *
     * @param[in] e l'eccezione con le prenotazioni in conflitto
     * @return il testo da mostrare all'utente
     */
    private String descriviConflitti(SovrapposizioneException e) {
        List<Prenotazione> entrambi = new ArrayList<>(e.getConflittiAula());
        entrambi.retainAll(e.getConflittiDocente());
        List<Prenotazione> soloAula = new ArrayList<>(e.getConflittiAula());
        soloAula.removeAll(entrambi);
        List<Prenotazione> soloDocente = new ArrayList<>(e.getConflittiDocente());
        soloDocente.removeAll(entrambi);

        StringBuilder testo = new StringBuilder(e.getMessage());
        aggiungiGruppo(testo, CONFLITTO_AULA_E_DOCENTE, entrambi);
        aggiungiGruppo(testo, CONFLITTO_AULA, soloAula);
        aggiungiGruppo(testo, CONFLITTO_DOCENTE, soloDocente);
        return testo.toString();
    }

    /**
     * @brief Aggiunge al testo un gruppo di conflitti, se non è vuoto.
     * @param[in,out] testo il testo da completare
     * @param[in] titolo il titolo del gruppo
     * @param[in] prenotazioni le prenotazioni del gruppo
     */
    private void aggiungiGruppo(StringBuilder testo, String titolo, List<Prenotazione> prenotazioni) {
        if (!prenotazioni.isEmpty()) {
            testo.append("\n\n").append(titolo);

            // Le occorrenze della stessa serie condividono lo stesso oggetto
            // SerieRicorrente: le raggruppiamo per evitare un messaggio enorme.
            Map<SerieRicorrente, List<Prenotazione>> serie = new LinkedHashMap<>();
            for (Prenotazione p : prenotazioni) {
                if (p.getSerie() == null) {
                    testo.append("\n- ").append(Avvisi.descrivi(p));
                } else {
                    serie.computeIfAbsent(p.getSerie(), chiave -> new ArrayList<>()).add(p);
                }
            }

            for (List<Prenotazione> occorrenze : serie.values()) {
                Prenotazione rappresentativa = occorrenze.get(0);
                testo.append("\n- ").append(Avvisi.descrivi(rappresentativa));
                if (occorrenze.size() > 1) {
                    testo.append("\n  Serie ricorrente: ")
                            .append(occorrenze.size())
                            .append(" occorrenze in conflitto, fino al ")
                            .append(rappresentativa.getSerie().getDataTermine())
                            .append(".");
                }
            }
        }
    }
}
