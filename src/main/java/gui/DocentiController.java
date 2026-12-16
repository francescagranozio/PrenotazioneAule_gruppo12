/**
 * @file DocentiController.java
 * @brief Controller della scheda Docenti.
 */
package gui;

import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Docente;
import model.Prenotazione;
import persistence.PersistenzaException;
import service.ConsultazionePrenotazioni;
import service.DatiNonValidiException;
import service.DuplicatoException;
import service.GestoreDocenti;
import service.OperazioneNonConsentitaException;

/**
 * @brief Controller della schermata DocentiView.fxml: gestisce le azioni
 * dell'utente sui docenti e le inoltra a GestoreDocenti.
 *
 * Viene creato da FXMLLoader con il costruttore senza argomenti; i componenti
 * della schermata sono iniettati nei campi annotati con \@FXML e i service
 * arrivano con inizializza().
 *
 * Usa ConsultazionePrenotazioni per conoscere le prenotazioni non concluse di
 * un docente, che bloccano l'eliminazione e vanno mostrate all'utente. Gli
 * errori segnalati dai service con un'eccezione sono mostrati tramite Avvisi.
 */
public class DocentiController {

    /**
     * @brief Criteri di ricerca dei docenti.
     */
    public enum Criterio {
        COGNOME, ///< ricerca per cognome, anche parziale
        EMAIL     ///< ricerca per e-mail istituzionale
    }
    
    private static final String ERRORE_SALVATAGGIO = "Salvataggio non riuscito, l'operazione è stata annullata.\n";
    private static final String ERRORE_ELIMINAZIONE
            = "Il docente non può essere eliminato perché ha prenotazioni future o in corso:";
    private static final String CONFERMA_ELIMINAZIONE = "Eliminare il docente ";
    private static final String INFO_NUOVO_DOCENTE
            = "Un docente è selezionato: premi Annulla per svuotare il form e inserire un nuovo docente.";
    private static final String NESSUN_RISULTATO = "Nessun docente corrisponde alla ricerca.";
    private static final String ESITO_INSERIMENTO = "Docente registrato.";
    private static final String ESITO_MODIFICA = "Docente modificato.";
    private static final String NESSUNA_MODIFICA = "Nessuna modifica effettuata.";
    private static final String ESITO_ELIMINAZIONE = "Docente eliminato.";


    @FXML
    private ComboBox<Criterio> cmbCriterio;   ///< criterio di ricerca
    @FXML
    private TextField tfdValoreRicerca;       ///< valore da cercare
    @FXML
    private TableView<Docente> tblDocenti;    ///< elenco dei docenti
    @FXML
    private TableColumn<Docente, String> colCognome;  ///< colonna Cognome
    @FXML
    private TableColumn<Docente, String> colNome;     ///< colonna Nome
    @FXML
    private TableColumn<Docente, String> colEmail;    ///< colonna E-mail
    @FXML
    private TextField tfdEmail;               ///< campo e-mail del form
    @FXML
    private TextField tfdNome;                ///< campo nome del form
    @FXML
    private TextField tfdCognome;             ///< campo cognome del form
    @FXML
    private Button btnModifica;               ///< pulsante Modifica
    @FXML
    private Button btnElimina;                ///< pulsante Elimina

    private GestoreDocenti gestore; ///< service usato dalla scheda
    private ConsultazionePrenotazioni consultazione; ///< consultazione delle prenotazioni

    /**
     * @brief Riceve i service usati dalla scheda.
     *
     * Chiamato da FinestraPrincipaleController.inizializza(), perché FXMLLoader
     * non può passare i service al costruttore.
     *
     * @param[in] gestore il gestore dei docenti
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @pre gestore != null e consultazione != null
     */
    public void inizializza(GestoreDocenti gestore, ConsultazionePrenotazioni consultazione) {
        this.gestore = gestore;
        this.consultazione = consultazione;
    }

    /**
     * @brief Configura la schermata dopo l'iniezione dei componenti.
     *
     * Chiamato da FXMLLoader. Le colonne di tblDocenti sono dichiarate nel file
     * FXML; qui si imposta con setCellValueFactory quale dato del docente
     * mostra ciascuna. Imposta inoltre le scelte di cmbCriterio e abilita
     * Modifica ed Elimina solo quando un docente è selezionato, copiandone i
     * dati nel form. Con un docente selezionato il campo tfdEmail è di sola
     * lettura, perché l'indirizzo e-mail non è modificabile.
     */
    @FXML
    private void initialize() {
        colCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        cmbCriterio.setItems(FXCollections.observableArrayList(Criterio.values()));
        cmbCriterio.getSelectionModel().selectFirst();

        btnModifica.disableProperty().bind(tblDocenti.getSelectionModel().selectedItemProperty().isNull());
        btnElimina.disableProperty().bind(tblDocenti.getSelectionModel().selectedItemProperty().isNull());
        tblDocenti.getSelectionModel().selectedItemProperty().addListener((osservato, prima, docente) -> {
            if (docente != null) {
                tfdEmail.setText(docente.getEmail());
                tfdNome.setText(docente.getNome());
                tfdCognome.setText(docente.getCognome());
                tfdEmail.setEditable(false);
            }
        });
    }

    /**
     * @brief Ricarica la lista dei docenti, ordinata per cognome e nome
     * (GestoreDocenti.getDocentiOrdinati).
     */
    public void aggiorna() {
        svuotaForm();
        mostraDocenti(gestore.getDocentiOrdinati());
    }

    /**
     * @brief Cerca i docenti con il criterio scelto in cmbCriterio e il valore
     * inserito.
     * 
     * Chiama cercaPerCognome o cercaPerEmail. Prima di mostrare i risultati
     * svuota il form, perché la nuova lista toglie la selezione dalla tabella.
     * Se non ci sono risultati lo comunica con Avvisi.mostraInfo.
     */
    @FXML
    private void cercaDocenti() {
        String valore = tfdValoreRicerca.getText();
        List<Docente> risultato = new ArrayList<>();
        try {
            if (cmbCriterio.getValue() == Criterio.COGNOME) {
                risultato = gestore.cercaPerCognome(valore);
            } else {
                Docente trovato = gestore.cercaPerEmail(valore);
                if (trovato != null) {
                    risultato.add(trovato);
                }
            }
        } catch (DatiNonValidiException e) {
            Avvisi.mostraErrore(e.getMessage());
            return;
        }
        svuotaForm();
        mostraDocenti(risultato);
        if (risultato.isEmpty()) {
            Avvisi.mostraInfo(NESSUN_RISULTATO);
        }
    }

    /**
     * @brief Svuota la ricerca e mostra di nuovo tutti i docenti.
     */
    @FXML
    private void mostraTutti() {
        tfdValoreRicerca.clear();
        aggiorna();
    }

    /**
     * @brief Inserisce un nuovo docente con i dati del form.
     */
    @FXML
    private void inserisciDocente() {
        if (tblDocenti.getSelectionModel().getSelectedItem() != null) {
            Avvisi.mostraInfo(INFO_NUOVO_DOCENTE);
            return;
        }
        Docente nuovo = new Docente(tfdEmail.getText().trim(), tfdNome.getText().trim(), tfdCognome.getText().trim());
        try {
            gestore.aggiungi(nuovo);
            aggiorna();
            Avvisi.mostraInfo(ESITO_INSERIMENTO);
        } catch (DatiNonValidiException | DuplicatoException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }
    }

    /**
     * @brief Modifica il docente selezionato con i dati del form.
     * 
     * L'e-mail non si modifica: nuoviDati è costruito con l'e-mail del docente
     * selezionato e con il nome e il cognome presenti nel form.
     */
    @FXML
    private void modificaDocente() {
        Docente docente = tblDocenti.getSelectionModel().getSelectedItem();
        if (docente == null) {
            return;
        }
        Docente nuoviDati = new Docente(docente.getEmail(), tfdNome.getText().trim(), tfdCognome.getText().trim());
        if (docente.getNome().equals(nuoviDati.getNome())
                && docente.getCognome().equals(nuoviDati.getCognome())) {
            Avvisi.mostraInfo(NESSUNA_MODIFICA);
            return;
        }
        try {
            gestore.modifica(docente, nuoviDati);
            // Il docente è lo stesso oggetto già contenuto nella tabella.
            // Forziamo il refresh per aggiornare subito le celle dopo i setter.
            tblDocenti.refresh();
            svuotaForm();
            mostraDocenti(gestore.getDocentiOrdinati());
            Avvisi.mostraInfo(ESITO_MODIFICA);
        }catch (DatiNonValidiException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }
    }

    /**
     * @brief Elimina il docente selezionato, se non ha prenotazioni non
     * concluse.
     *
     * Ordine dei passi: 
     * - chiede a consultazione.getPrenotazioniNonConcluse(docente) le prenotazioni che bloccano l'eliminazione; 
     * - se la lista non è vuota, le mostra e si ferma;
     * - se è vuota, chiede conferma all'utente; 
     * - solo dopo la conferma chiama gestore.elimina.
     */
    @FXML
    private void eliminaDocente() {
        Docente docente = tblDocenti.getSelectionModel().getSelectedItem();
        List<Prenotazione> bloccanti = consultazione.getPrenotazioniNonConcluse(docente);
        if (!bloccanti.isEmpty()) {
            Avvisi.mostraErrore(ERRORE_ELIMINAZIONE, bloccanti);
            return;
        }
        if (!Avvisi.chiediConferma(CONFERMA_ELIMINAZIONE + docente.getCognome() + " " + docente.getNome() + "?")) {
            return;
        }
        try {
            gestore.elimina(docente);
            aggiorna();
            Avvisi.mostraInfo(ESITO_ELIMINAZIONE);
        } catch (OperazioneNonConsentitaException e) {
            Avvisi.mostraErrore(e.getMessage(), e.getPrenotazioniCoinvolte());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }
    }

    /**
     * @brief Esce dall'inserimento o dalla modifica senza salvare.
     */
    @FXML
    private void annulla() {
        svuotaForm();
    }

    /**
     * @brief Mostra in tblDocenti i docenti ricevuti.
     * @param[in] docenti i docenti da mostrare
     */
    private void mostraDocenti(List<Docente> docenti) {
        tblDocenti.setItems(FXCollections.observableArrayList(docenti)); 
        tblDocenti.refresh();
        
    }
    /**
     * @brief Svuota i campi del form e toglie la selezione dalla tabella.
     * 
     * Rende di nuovo modificabile tfdEmail, per l'inserimento di un nuovo
     * docente.
     */
    private void svuotaForm() {
        tblDocenti.getSelectionModel().clearSelection();
        tfdEmail.clear();
        tfdNome.clear(); 
        tfdCognome.clear(); 
        tfdEmail.setEditable(true);
    }

}
