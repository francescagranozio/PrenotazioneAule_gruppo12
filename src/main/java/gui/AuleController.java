/**
 * @file AuleController.java
 * @brief Controller della scheda Aule.
 */
package gui;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Aula;
import service.ConsultazionePrenotazioni;
import service.GestoreAule;

/**
 * @brief Controller della schermata AuleView.fxml: gestisce le azioni
 * dell'utente sulle aule e le inoltra a GestoreAule.
 *
 * Viene creato da FXMLLoader con il costruttore senza argomenti quando viene
 * caricato AuleView.fxml; i componenti della schermata sono iniettati nei campi
 * annotati con \@FXML. I service arrivano dopo, con inizializza().
 *
 *
 * Usa ConsultazionePrenotazioni per conoscere le prenotazioni non concluse di
 * un'aula: servono per chiedere conferma prima di una modifica e per mostrare
 * le prenotazioni che bloccano l'eliminazione. Gli errori segnalati dai
 * service con un'eccezione sono mostrati tramite Avvisi.
 */
public class AuleController {

    /**
     * @brief Criteri di ricerca delle aule.
     */
    public enum Criterio {
        NOME, ///< ricerca per nome, anche parziale
        CODICE, ///< ricerca per codice identificativo
        CAPIENZA_MINIMA  ///< ricerca per capienza minima
    }

    @FXML
    private ComboBox<Criterio> cmbCriterio;   ///< criterio di ricerca
    @FXML
    private TextField tfdValoreRicerca;       ///< valore da cercare
    @FXML
    private TableView<Aula> tblAule;          ///< elenco delle aule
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
    private TextField tfdCodice;              ///< campo codice del form
    @FXML
    private TextField tfdNome;                ///< campo nome del form
    @FXML
    private TextField tfdEdificio;            ///< campo edificio del form
    @FXML
    private TextField tfdPiano;               ///< campo piano del form
    @FXML
    private TextField tfdCapienza;            ///< campo capienza del form
    @FXML
    private Button btnModifica;               ///< pulsante Modifica
    @FXML
    private Button btnElimina;                ///< pulsante Elimina

    private GestoreAule gestore; ///< service usato dalla scheda
    private ConsultazionePrenotazioni consultazione; ///< consultazione delle prenotazioni

    /**
     * @brief Riceve i service usati dalla scheda.
     *
     * FXMLLoader crea il controller con il costruttore senza argomenti e non
     * può passargli i service: per questo li riceve con questo metodo, chiamato
     * da FinestraPrincipaleController.inizializza().
     *
     * @param[in] gestore il gestore delle aule
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @pre gestore != null e consultazione != null
     */
    public void inizializza(GestoreAule gestore, ConsultazionePrenotazioni consultazione) {
        this.gestore = gestore;
        this.consultazione = consultazione;
    }

    /**
     * @brief Configura la schermata dopo l'iniezione dei componenti.
     *
     * Chiamato da FXMLLoader. Le colonne di tblAule sono dichiarate nel file
     * FXML; qui si imposta con setCellValueFactory quale dato dell'aula mostra
     * ciascuna. Imposta inoltre le scelte di cmbCriterio e abilita Modifica ed
     * Elimina solo quando un'aula è selezionata, copiandone i dati nel form.
     */
    @FXML
    private void initialize() {
    }

    /**
     * @brief Ricarica la lista completa delle aule non eliminate
     * (GestoreAule.getAule).
     */
    public void aggiorna() {

    }

    /**
     * @brief Cerca le aule con il criterio scelto in cmbCriterio e il valore
     * inserito.
     *
     * Chiama cercaPerNome, cercaPerCodice o cercaPerCapienzaMinima. Se non ci
     * sono risultati lo comunica con Avvisi.mostraInfo.
     */
    @FXML
    private void cercaAule() {
    }

    /**
     * @brief Svuota la ricerca e mostra di nuovo tutte le aule.
     */
    @FXML
    private void mostraTutte() {

    }

    /**
     * @brief Inserisce una nuova aula con i dati del form.
     */
    @FXML
    private void inserisciAula() {
    }

    /**
     * @brief Modifica l'aula selezionata con i dati del form.
     *
     * Controlla prima i nuovi dati con GestoreAule.verificaModifica. Se l'aula
     * ha prenotazioni non concluse (consultazione.getPrenotazioniNonConcluse),
     * le mostra e chiede conferma all'utente prima di chiamare
     * GestoreAule.modifica.
     */
    @FXML
    private void modificaAula() {
    }

    /**
     * @brief Elimina l'aula selezionata, se non ha prenotazioni non concluse.
     *
     * Ordine dei passi come nel diagramma di sequenza SD03: 
     * - chiede a consultazione.getPrenotazioniNonConcluse(aula) le prenotazioni che bloccano l'eliminazione; 
     * - se la lista non è vuota, le mostra e si ferma;
     * - se è vuota, chiede conferma all'utente; 
     * - dopo la conferma chiama gestore.elimina.
     */
    @FXML
    private void eliminaAula() {

    }

    /**
     * @brief Esce dall'inserimento o dalla modifica senza salvare.
     */
    @FXML
    private void annulla() {
    }

    /**
     * @brief Mostra in tblAule le aule ricevute.
     * @param[in] aule le aule da mostrare
     */
    private void mostraAule(List<Aula> aule) {
    }

    /**
     * @brief Svuota i campi del form e toglie la selezione dalla tabella.
     */
    private void svuotaForm() {
    }

}
