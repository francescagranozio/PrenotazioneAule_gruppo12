/**
 * @file AuleView.java
 * @brief Vista per la gestione delle aule.
 */
package gui;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Aula;

/**
 * @brief Vista per la gestione delle aule.
 *
 * Mostra la lista delle aule, permette di cercarle scegliendo il
 * criterio (nome, codice o capienza minima) e contiene il form per
 * inserire, modificare ed eliminare un'aula.
 *
 * I controlli sono privati: AuleController legge e scrive i dati solo
 * tramite i metodi pubblici e registra le azioni con i metodi setOn...
 * La vista gestisce da sola gli aspetti di presentazione: copia nel
 * form l'aula selezionata e abilita Modifica ed Elimina solo quando
 * c'è una selezione.
 */

public class AuleView {
    /**
     * @brief Criteri di ricerca delle aule.
     */
    public enum Criterio {
        NOME, CODICE, CAPIENZA_MINIMA
    }

    private VBox root;

    
    private ComboBox<Criterio> cmbCriterio;
    private TextField tfdValoreRicerca;
    private Button btnCerca;
    private Button btnMostraTutte;

    
    private TableView<Aula> tblAule;
    private TableColumn<Aula, String> clmCodice;
    private TableColumn<Aula, String> clmNome;
    private TableColumn<Aula, String> clmEdificio;
    private TableColumn<Aula, String> clmPiano;
    private TableColumn<Aula, Integer> clmCapienza;

    
    private TextField tfdCodice;
    private TextField tfdNome;
    private TextField tfdEdificio;
    private TextField tfdPiano;
    private TextField tfdCapienza;
    private Button btnInserisci;
    private Button btnModifica;
    private Button btnElimina;
    private Button btnAnnulla;

    /**
     * @brief Crea i controlli della vista e li dispone nel layout.
     */
    public AuleView() {
        
    }

    /**
     * @brief Restituisce il nodo radice da inserire nella finestra principale.
     * @return il contenitore della vista
     */
    public VBox getRoot() {
        return root;
    }


    /**
     * @brief Restituisce il criterio di ricerca scelto.
     * @return il criterio, oppure null se non è stato scelto
     */
    public Criterio getCriterioRicerca() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il valore da cercare, così come è stato scritto.
     * @return il testo del campo di ricerca
     */
    public String getValoreRicerca() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Svuota il campo di ricerca.
     */
    public void svuotaRicerca() {
        
    }


    /**
     * @brief Mostra nella tabella le aule indicate.
     * @param[in] aule le aule da mostrare
     */
    public void mostraAule(List<Aula> aule) {
        
    }

    /**
     * @brief Restituisce l'aula selezionata nella tabella.
     * @return l'aula selezionata, oppure null se non c'è selezione
     */
    public Aula getAulaSelezionata() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    

    /**
     * @brief Restituisce il codice scritto nel form.
     * @return il testo del campo
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il nome scritto nel form.
     * @return il testo del campo
     */
    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'edificio scritto nel form.
     * @return il testo del campo
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il piano scritto nel form, da convertire nel controller.
     * @return il testo del campo
     */
    public String getPiano() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la capienza scritta nel form, da convertire nel controller.
     * @return il testo del campo
     */
    public String getCapienza() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Svuota il form e toglie la selezione dalla tabella.
     */
    public void svuotaForm() {
        
    }

    /**
     * @brief Registra l'azione del pulsante Cerca.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnCerca(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Mostra tutte.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnMostraTutte(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Inserisci.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnInserisci(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Modifica.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnModifica(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Elimina.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnElimina(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Annulla.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnAnnulla(EventHandler<ActionEvent> azione) {
        
    }
    
}
