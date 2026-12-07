/**
 * @file FormPrenotazioneView.java
 * @brief Form per l'inserimento di una prenotazione.
 */
package gui;

import java.time.LocalDate;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Aula;
import model.Docente;
import model.TipoAttivita;

/**
 * @brief Form per l'inserimento di una prenotazione singola o ricorrente.
 *
 * Non è una scheda: FormPrenotazioneController lo mostra in una finestra
 * separata, aperta dalla scheda Prenotazioni o dalla scheda Aule disponibili.
 * Inizio e fine hanno ciascuno una data e un'ora, perché una prenotazione può
 * durare più giorni (in Prenotazione inizio e fine sono LocalDateTime).
 *
 * La vista abilita la data di termine solo se la prenotazione è ricorrente e
 * Conferma solo se i campi obbligatori sono compilati.
 */
public class FormPrenotazioneView {

    private VBox root;
    private ComboBox<Aula> cmbAula;
    private ComboBox<Docente> cmbDocente;
    private ComboBox<TipoAttivita> cmbTipo;
    private TextField tfdDenominazione;
    private DatePicker dpDataInizio;
    private TextField tfdOraInizio;
    private DatePicker dpDataFine;
    private TextField tfdOraFine;
    private CheckBox chkRicorrente;
    private DatePicker dpDataTermine;
    private Button btnConferma;
    private Button btnAnnulla;

    /**
     * @brief Crea i controlli del form e li dispone nel layout.
     */
    public FormPrenotazioneView() {
        
    }

    /**
     * @brief Restituisce il nodo radice da inserire nella finestra del form.
     * @return il contenitore del form
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * @brief Imposta le aule e i docenti selezionabili.
     * @param[in] aule le aule non eliminate
     * @param[in] docenti i docenti non eliminati, ordinati per cognome e nome
     */
    public void impostaScelte(List<Aula> aule, List<Docente> docenti) {
        
    }

    /**
     * @brief Preseleziona un'aula, per esempio quella scelta tra le aule
     * disponibili.
     * @param[in] aula l'aula da preselezionare
     */
    public void selezionaAula(Aula aula) {
        
    }

    /**
     * @brief Restituisce l'aula scelta.
     * @return l'aula, oppure null se non è stata scelta
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il docente scelto.
     * @return il docente, oppure null se non è stato scelto
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il tipo di attività scelto.
     * @return il tipo, oppure null se non è stato scelto
     */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return il testo del campo
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la data di inizio.
     * @return la data, oppure null se non è stata scelta
     */
    public LocalDate getDataInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'ora di inizio, da convertire nel controller.
     * @return il testo del campo, nel formato hh:mm
     */
    public String getOraInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la data di fine.
     * @return la data, oppure null se non è stata scelta
     */
    public LocalDate getDataFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'ora di fine, da convertire nel controller.
     * @return il testo del campo, nel formato hh:mm
     */
    public String getOraFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Indica se è stata scelta la ricorrenza settimanale.
     * @return true se la prenotazione è ricorrente
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza.
     * @return la data, oppure null se non è stata scelta
     */
    public LocalDate getDataTermine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Svuota tutti i campi del form.
     */
    public void svuota() {
        
    }

    /**
     * @brief Registra l'azione del pulsante Conferma.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnConferma(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Annulla.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnAnnulla(EventHandler<ActionEvent> azione) {
        
    }
}
