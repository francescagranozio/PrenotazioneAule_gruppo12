/**
 * @file DisponibilitaView.java
 * @brief Vista della scheda Aule disponibili.
 */
package gui;

import java.time.LocalDate;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Aula;

/**
 * @brief Vista per la ricerca delle aule disponibili in una data e in una
 * fascia oraria, con capienza minima facoltativa. . Dai risultati si può
 * prenotare l'aula selezionata. La vista abilita Cerca solo se data e ore sono
 * compilate e Prenota solo se c'è un'aula selezionata.
 */
public class DisponibilitaView {

    private VBox root;

    private DatePicker dpData;
    private TextField tfdOraInizio;
    private TextField tfdOraFine;
    private TextField tfdCapienzaMin;
    private Button btnCerca;

    private TableView<Aula> tblAuleDisponibili;
    private TableColumn<Aula, String> clmCodice;
    private TableColumn<Aula, String> clmNome;
    private TableColumn<Aula, String> clmEdificio;
    private TableColumn<Aula, String> clmPiano;
    private TableColumn<Aula, Integer> clmCapienza;
    private Button btnPrenota;

    /**
     * @brief Crea i controlli della vista e li dispone nel layout.
     */
    public DisponibilitaView() {
        
    }

    /**
     * @brief Restituisce il nodo radice da inserire nella finestra principale.
     * @return il contenitore della vista
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * @brief Restituisce la data della ricerca.
     * @return la data, oppure null se non è stata scelta
     */
    public LocalDate getData() {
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
     * @brief Restituisce l'ora di fine, da convertire nel controller.
     * @return il testo del campo, nel formato hh:mm
     */
    public String getOraFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la capienza minima, da convertire nel controller.
     * @return il testo del campo; una stringa vuota se non è stata indicata
     */
    public String getCapienzaMinima() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Mostra nella tabella le aule disponibili trovate.
     * @param[in] aule le aule da mostrare
     */
    public void mostraAule(List<Aula> aule) {
        
    }

    /**
     * @brief Restituisce l'aula selezionata tra i risultati.
     * @return l'aula selezionata, oppure null se non c'è selezione
     */
    public Aula getAulaSelezionata() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Registra l'azione del pulsante Cerca.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnCerca(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Prenota aula selezionata.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnPrenota(EventHandler<ActionEvent> azione) {
        
    }
}
