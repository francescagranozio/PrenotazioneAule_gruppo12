/**
 * @file PrenotazioniController.java
 * @brief Controller della scheda Prenotazioni.
 */
package gui;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import model.Aula;
import model.Docente;
import model.Prenotazione;
import model.StatoPrenotazione;
import model.TipoAttivita;
import persistence.PersistenzaException;
import service.ConsultazionePrenotazioni;
import service.GestorePrenotazioni;
import service.OperazioneNonConsentitaException;

/**
 * @brief Controller della schermata PrenotazioniView.fxml: gestisce lista,
 * filtri, inserimento e cancellazione delle prenotazioni.
 *
 * Usa ConsultazionePrenotazioni per la lista e i filtri, GestorePrenotazioni
 * per le cancellazioni e FormPrenotazioneController per aprire il form di
 * inserimento.
 *
 * L'istante corrente si legge dal Clock ricevuto con inizializza()
 * (LocalDateTime.now(orologio)), mai con LocalDateTime.now(), come nei service.
 * Il controller lo calcola a ogni ricaricamento della lista e lo usa per la
 * colonna Stato e per abilitare i comandi di cancellazione.
 */
public class PrenotazioniController {

    private static final String ETICHETTA_RICORRENTE = "Sì";
    private static final String ERRORE_SALVATAGGIO = "Salvataggio non riuscito, l'operazione è stata annullata.\n";
    private static final String CONFERMA_CANCELLAZIONE = "Cancellare la prenotazione?\n";
    private static final String CONFERMA_SERIE = "Verranno cancellate %d occorrenze future della serie:";
    private static final String ESITO_SERIE = "Occorrenze cancellate: %d.";
    private static final String NESSUN_RISULTATO = "Nessuna prenotazione corrisponde al filtro.";
    private static final String FILTRO_AULA = "Filtro applicato: aula ";
    private static final String FILTRO_DOCENTE = "Filtro applicato: docente ";

    @FXML
    private ComboBox<Aula> cmbFiltroAula;            ///< filtro per aula, comprese le eliminate
    @FXML
    private ComboBox<Docente> cmbFiltroDocente;      ///< filtro per docente, compresi gli eliminati
    @FXML
    private Label lblFiltroApplicato;                ///< descrizione del filtro attivo
    @FXML
    private TableView<Prenotazione> tblPrenotazioni; ///< elenco delle prenotazioni
    @FXML
    private TableColumn<Prenotazione, String> colInizio;            ///< data e ora di inizio
    @FXML
    private TableColumn<Prenotazione, String> colFine;              ///< data e ora di fine
    @FXML
    private TableColumn<Prenotazione, String> colAula;              ///< aula prenotata
    @FXML
    private TableColumn<Prenotazione, String> colDocente;           ///< docente responsabile
    @FXML
    private TableColumn<Prenotazione, TipoAttivita> colTipo;        ///< tipo di attività
    @FXML
    private TableColumn<Prenotazione, String> colDenominazione;     ///< denominazione dell'attività
    @FXML
    private TableColumn<Prenotazione, StatoPrenotazione> colStato;  ///< stato calcolato con getStato(adesso)
    @FXML
    private TableColumn<Prenotazione, String> colRicorrente;        ///< indica se fa parte di una serie
    @FXML
    private Button btnCancellaSingola;               ///< pulsante Cancella prenotazione
    @FXML
    private Button btnCancellaSerie;                 ///< pulsante Cancella serie

    private ConsultazionePrenotazioni consultazione; ///< consultazione delle prenotazioni
    private GestorePrenotazioni gestore; ///< gestore delle prenotazioni
    private FormPrenotazioneController formController; ///< form di inserimento condiviso
    private Clock orologio; ///< orologio da cui leggere l'istante corrente
    private LocalDateTime adesso; ///< istante dell'ultimo ricaricamento, usato per la colonna Stato
    private boolean aggiornamentoFiltri; ///< true mentre aggiorna() ricarica le voci dei filtri

    /**
     * @brief Riceve i service, il form e l'orologio.
     *
     * Chiamato da FinestraPrincipaleController.inizializza(), perché FXMLLoader
     * non può passarli al costruttore.
     *
     * @param[in] consultazione il servizio di consultazione delle prenotazioni
     * @param[in] gestore il gestore delle prenotazioni, usato per le
     * cancellazioni
     * @param[in] formController il controller del form di inserimento
     * @param[in] orologio l'orologio da cui leggere l'istante corrente, lo
     * stesso passato ai service
     * @pre nessun parametro è null
     */
    public void inizializza(ConsultazionePrenotazioni consultazione, GestorePrenotazioni gestore,
            FormPrenotazioneController formController, Clock orologio) {
        this.consultazione = consultazione;
        this.gestore = gestore;
        this.formController = formController;
        this.orologio = orologio;
    }

    /**
     * @brief Configura la schermata dopo l'iniezione dei componenti.
     *
     * Chiamato da FXMLLoader. Le colonne di tblPrenotazioni sono dichiarate nel
     * file FXML; qui si imposta con setCellValueFactory quale dato mostra
     * ciascuna. La colonna Stato usa getStato(adesso), con adesso aggiornato a
     * ogni ricaricamento; la colonna Ricorrente usa getSerie(). Abilita inoltre
     * i pulsanti di cancellazione solo quando è selezionata una prenotazione
     * futura (Cancella serie solo se fa parte di una serie).
     */
    @FXML
    private void initialize() {
        colInizio.setCellValueFactory(c -> new SimpleStringProperty(Avvisi.FORMATO_DATA_ORA.format(c.getValue().getInizio())));
        colFine.setCellValueFactory(c -> new SimpleStringProperty(Avvisi.FORMATO_DATA_ORA.format(c.getValue().getFine())));
        colAula.setCellValueFactory(c -> new SimpleStringProperty(descriviAula(c.getValue().getAula())));
        colDocente.setCellValueFactory(c -> new SimpleStringProperty(descriviDocente(c.getValue().getDocente())));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDenominazione.setCellValueFactory(new PropertyValueFactory<>("denominazione"));
        colStato.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStato(adesso)));
        colStato.setCellFactory(colonna -> new TableCell<Prenotazione, StatoPrenotazione>() {
            @Override
            protected void updateItem(StatoPrenotazione stato, boolean vuota) {
                super.updateItem(stato, vuota);
                setText(vuota || stato == null ? null : etichetta(stato));
            }
        });
        colRicorrente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSerie() != null ? ETICHETTA_RICORRENTE : ""));

        cmbFiltroAula.setConverter(new StringConverter<Aula>() {
            @Override
            public String toString(Aula aula) {
                return aula == null ? "" : descriviAula(aula) + (aula.isEliminata() ? " (eliminata)" : "");
            }

            @Override
            public Aula fromString(String testo) {
                return null;
            }
        });
        cmbFiltroDocente.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente docente) {
                return docente == null ? "" : descriviDocente(docente) + (docente.isEliminato() ? " (eliminato)" : "");
            }

            @Override
            public Docente fromString(String testo) {
                return null;
            }
        });

        btnCancellaSingola.setDisable(true);
        btnCancellaSerie.setDisable(true);
        tblPrenotazioni.getSelectionModel().selectedItemProperty().addListener((osservato, prima, p) -> {
            boolean futura = p != null && p.getStato(LocalDateTime.now(orologio)) == StatoPrenotazione.FUTURA;
            btnCancellaSingola.setDisable(!futura);
            btnCancellaSerie.setDisable(!futura || p.getSerie() == null);
        });
    }

    /**
     * @brief Ricarica le voci dei filtri e la lista, mantenendo il filtro
     * attivo.
     *
     * Le voci dei filtri comprendono anche aule e docenti eliminati
     * (getAulePerFiltro, getDocentiPerFiltro), contrassegnati come eliminati.
     * Prima di mostrare la lista legge l'istante corrente dall'orologio.
     */
    public void aggiorna() {
        Aula filtroAula = cmbFiltroAula.getValue();
        Docente filtroDocente = cmbFiltroDocente.getValue();
        aggiornamentoFiltri = true;
        cmbFiltroAula.setItems(FXCollections.observableArrayList(consultazione.getAulePerFiltro()));
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(consultazione.getDocentiPerFiltro()));
        cmbFiltroAula.setValue(filtroAula);
        cmbFiltroDocente.setValue(filtroDocente);
        aggiornamentoFiltri = false;
        ricaricaLista();
    }

    /**
     * @brief Mostra solo le prenotazioni dell'aula scelta e azzera il filtro
     * per docente.
     */
    @FXML
    private void filtraPerAula() {
        if (aggiornamentoFiltri || cmbFiltroAula.getValue() == null) {
            return;
        }
        cmbFiltroDocente.setValue(null);
        ricaricaLista();
        avvisaSeVuota();
    }

    /**
     * @brief Mostra solo le prenotazioni del docente scelto e azzera il filtro
     * per aula.
     */
    @FXML
    private void filtraPerDocente() {
        if (aggiornamentoFiltri || cmbFiltroDocente.getValue() == null) {
            return;
        }
        cmbFiltroAula.setValue(null);
        ricaricaLista();
        avvisaSeVuota();
    }

    /**
     * @brief Rimuove i filtri e mostra tutte le prenotazioni ordinate per data
     * e ora.
     */
    @FXML
    private void rimuoviFiltri() {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        ricaricaLista();
    }

    /**
     * @brief Apre il form di inserimento e, se la prenotazione viene inserita,
     * aggiorna la lista.
     */
    @FXML
    private void nuovaPrenotazione() {
        if (formController.apri(null)) {
            ricaricaLista();
        }
    }

    /**
     * @brief Cancella la prenotazione selezionata, dopo la conferma
     * dell'utente.
     */
    @FXML
    private void cancellaPrenotazione() {
        Prenotazione p = tblPrenotazioni.getSelectionModel().getSelectedItem();
        if (!Avvisi.chiediConferma(CONFERMA_CANCELLAZIONE + Avvisi.descrivi(p))) {
            return;
        }
        try {
            gestore.cancella(p);
        } catch (OperazioneNonConsentitaException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }
        ricaricaLista();
    }

    /**
     * @brief Cancella le occorrenze future della serie selezionata (SD02).
     *
     * Prima chiede conferma indicando quante occorrenze verranno cancellate
     * (getOccorrenzeFuture), poi mostra quante sono state cancellate
     * veramente (valore restituito da cancellaOccorrenzeFuture).
     */
    @FXML
    private void cancellaSerie() {
        Prenotazione p = tblPrenotazioni.getSelectionModel().getSelectedItem();
        List<Prenotazione> future = gestore.getOccorrenzeFuture(p);
        if (!Avvisi.chiediConferma(String.format(CONFERMA_SERIE, future.size()), future)) {
            return;
        }
        try {
            int cancellate = gestore.cancellaOccorrenzeFuture(p);
            Avvisi.mostraInfo(String.format(ESITO_SERIE, cancellate));
        } catch (OperazioneNonConsentitaException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }
        ricaricaLista();
    }

    /**
     * @brief Mostra in tblPrenotazioni le prenotazioni ricevute.
     * @param[in] prenotazioni le prenotazioni da mostrare, già ordinate
     */
    private void mostraPrenotazioni(List<Prenotazione> prenotazioni) {
        tblPrenotazioni.setItems(FXCollections.observableArrayList(prenotazioni));
    }

    /**
     * @brief Mostra in lblFiltroApplicato quale filtro è attivo.
     * @param[in] descrizione il testo da mostrare, vuoto se non ci sono filtri
     */
    private void mostraFiltroApplicato(String descrizione) {
        lblFiltroApplicato.setText(descrizione);
    }

    /**
     * @brief Legge l'istante corrente e mostra la lista secondo il filtro
     * attivo.
     *
     * Se è scelta un'aula mostra le sue prenotazioni, se è scelto un docente
     * le sue, altrimenti tutte. Aggiorna anche lblFiltroApplicato.
     */
    private void ricaricaLista() {
        adesso = LocalDateTime.now(orologio);
        Aula aula = cmbFiltroAula.getValue();
        Docente docente = cmbFiltroDocente.getValue();
        if (aula != null) {
            mostraPrenotazioni(consultazione.filtraPerAula(aula));
            mostraFiltroApplicato(FILTRO_AULA + cmbFiltroAula.getConverter().toString(aula));
        } else if (docente != null) {
            mostraPrenotazioni(consultazione.filtraPerDocente(docente));
            mostraFiltroApplicato(FILTRO_DOCENTE + cmbFiltroDocente.getConverter().toString(docente));
        } else {
            mostraPrenotazioni(consultazione.getPrenotazioniOrdinate());
            mostraFiltroApplicato("");
        }
    }

    /**
     * @brief Informa l'utente se il filtro appena applicato non ha risultati.
     */
    private void avvisaSeVuota() {
        if (tblPrenotazioni.getItems().isEmpty()) {
            Avvisi.mostraInfo(NESSUN_RISULTATO);
        }
    }

    /**
     * @brief Descrive un'aula con codice e nome.
     * @param[in] aula l'aula da descrivere
     * @return il testo da mostrare
     */
    private static String descriviAula(Aula aula) {
        return aula.getCodice() + " - " + aula.getNome();
    }

    /**
     * @brief Descrive un docente con cognome e nome.
     * @param[in] docente il docente da descrivere
     * @return il testo da mostrare
     */
    private static String descriviDocente(Docente docente) {
        return docente.getCognome() + " " + docente.getNome();
    }

    /**
     * @brief Restituisce l'etichetta di uno stato da mostrare nella colonna
     * Stato.
     * @param[in] stato lo stato della prenotazione
     * @return "futura", "in corso" oppure "conclusa"
     */
    private static String etichetta(StatoPrenotazione stato) {
        switch (stato) {
            case FUTURA:
                return "futura";
            case IN_CORSO:
                return "in corso";
            default:
                return "conclusa";
        }
    }
}
