/**
 * @file FormPrenotazioneController.java
 * @brief Controller del form di inserimento di una prenotazione.
 */
package gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Aula;
import model.Docente;
import model.TipoAttivita;
import service.GestoreAule;
import service.GestoreDocenti;
import service.GestorePrenotazioni;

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
    private DatePicker dpData;                ///< data della prenotazione
    @FXML
    private TextField tfdOraInizio;           ///< ora di inizio (hh:mm)
    @FXML
    private TextField tfdOraFine;             ///< ora di fine (hh:mm)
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
     */
    @FXML
    private void initialize() {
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
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Crea la prenotazione con i dati del form e la inoltra al gestore.
     *
     * Chiama inserisciSingola oppure inserisciRicorrente in base alla
     * chkRicorrente. In caso di SovrapposizioneException mostra le prenotazioni
     * in conflitto indicando se il conflitto riguarda l'aula, il docente o
     * entrambi, usando getConflittiAula e getConflittiDocente, e lascia il form
     * aperto. In caso di successo chiude la finestra.
     */
    @FXML
    private void confermaPrenotazione() {
    }

    /**
     * @brief Chiude il form senza salvare.
     */
    @FXML
    private void annulla() {
    }

    /**
     * @brief Svuota tutti i campi del form.
     */
    private void svuota() {
    }
}
