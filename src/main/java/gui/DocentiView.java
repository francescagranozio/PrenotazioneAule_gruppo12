/**
 * @file DocentiView.java
 * @brief Vista per la gestione dei docenti.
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
import model.Docente;

/**
 * @brief Vista per la gestione dei docenti.
 *
 * Mostra la lista dei docenti ordinata per cognome e nome, permette di cercarli
 * scegliendo il criterio (cognome o e-mail, che è il codice identificativo) e
 * contiene il form per inserire, modificare ed eliminare un docente.
 *
 * I controlli sono privati: DocentiController usa solo i metodi pubblici. La
 * vista copia nel form il docente selezionato e abilita Modifica ed Elimina
 * solo quando c'è una selezione.
 */
public class DocentiView {

    /**
     * @brief Criteri di ricerca dei docenti.
     */
    public enum Criterio {
        COGNOME, EMAIL
    }

    private VBox root;

    private ComboBox<Criterio> cmbCriterio;
    private TextField tfdValoreRicerca;
    private Button btnCerca;
    private Button btnMostraTutti;

    private TableView<Docente> tblDocenti;
    private TableColumn<Docente, String> clmCognome;
    private TableColumn<Docente, String> clmNome;
    private TableColumn<Docente, String> clmEmail;

    private TextField tfdEmail;
    private TextField tfdNome;
    private TextField tfdCognome;
    private Button btnInserisci;
    private Button btnModifica;
    private Button btnElimina;
    private Button btnAnnulla;

    /**
     * @brief Crea i controlli della vista e li dispone nel layout.
     */
    public DocentiView() {
        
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
     * @brief Mostra nella tabella i docenti indicati, nell'ordine ricevuto.
     * @param[in] docenti i docenti da mostrare
     */
    public void mostraDocenti(List<Docente> docenti) {
        
    }

    /**
     * @brief Restituisce il docente selezionato nella tabella.
     * @return il docente selezionato, oppure null se non c'è selezione
     */
    public Docente getDocenteSelezionato() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    
    /**
     * @brief Restituisce l'e-mail scritta nel form.
     * @return il testo del campo
     */
    public String getEmail() {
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
     * @brief Restituisce il cognome scritto nel form.
     * @return il testo del campo
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Svuota il form e toglie la selezione dalla tabella.
     */
    public void svuotaForm() {
        // da completare in fase di implementazione
    }

    
    /**
     * @brief Registra l'azione del pulsante Cerca.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnCerca(EventHandler<ActionEvent> azione) {
        
    }

    /**
     * @brief Registra l'azione del pulsante Mostra tutti.
     * @param[in] azione l'azione da eseguire
     */
    public void setOnMostraTutti(EventHandler<ActionEvent> azione) {
        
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
