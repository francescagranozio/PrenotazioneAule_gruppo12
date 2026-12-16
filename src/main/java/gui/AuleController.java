/**
 * @file AuleController.java
 * @brief Controller della scheda Aule.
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
import javafx.util.StringConverter;
import model.Aula;
import model.Prenotazione;
import persistence.PersistenzaException;
import service.ConsultazionePrenotazioni;
import service.DatiNonValidiException;
import service.DuplicatoException;
import service.GestoreAule;
import service.OperazioneNonConsentitaException;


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
 * le prenotazioni che bloccano l'eliminazione . Gli errori segnalati dai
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

    private static final String ERRORE_PIANO = "Il piano deve essere un numero intero.";
    private static final String ERRORE_CAPIENZA = "La capienza deve essere un numero intero positivo.";
    private static final String ERRORE_CAPIENZA_MINIMA = "La capienza minima deve essere un numero intero positivo.";
    private static final String ERRORE_SALVATAGGIO = "Salvataggio non riuscito, l'operazione è stata annullata.\n";
    private static final String ERRORE_ELIMINAZIONE
            = "L'aula non può essere eliminata perché ha prenotazioni future o in corso:";
    private static final String CONFERMA_MODIFICA
            = "L'aula ha prenotazioni future o in corso, che mostreranno i nuovi dati:";
    private static final String CONFERMA_ELIMINAZIONE = "Eliminare l'aula ";
    private static final String INFO_NUOVA_AULA
            = "Un'aula è selezionata: premi Annulla per svuotare il form e inserire una nuova aula.";
    private static final String NESSUN_RISULTATO = "Nessuna aula corrisponde alla ricerca.";
    private static final String ESITO_INSERIMENTO = "Aula registrata.";
    private static final String ESITO_MODIFICA = "Aula modificata.";
    private static final String NESSUNA_MODIFICA = "Nessuna modifica effettuata.";
    private static final String ESITO_ELIMINAZIONE = "Aula eliminata.";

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
    * Con un'aula selezionata il campo tfdCodice è di sola lettura, perché il
     * codice identificativo non è modificabile.
    */
    @FXML
    private void initialize() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        cmbCriterio.setConverter(new StringConverter<Criterio>() {
            @Override
            public String toString(Criterio criterio) {
                return criterio == null ? "" : criterio.name().replace('_', ' ');
            }

            @Override
            public Criterio fromString(String testo) {
                return testo == null || testo.trim().isEmpty()
                        ? null
                        : Criterio.valueOf(testo.replace(' ', '_'));
            }
        });
        cmbCriterio.setItems(FXCollections.observableArrayList(Criterio.values()));
        cmbCriterio.getSelectionModel().selectFirst();

        btnModifica.disableProperty().bind(tblAule.getSelectionModel().selectedItemProperty().isNull());
        btnElimina.disableProperty().bind(tblAule.getSelectionModel().selectedItemProperty().isNull());
        tblAule.getSelectionModel().selectedItemProperty().addListener((osservato, prima, aula) -> {
            if (aula != null) {
                tfdCodice.setText(aula.getCodice());
                tfdNome.setText(aula.getNome());
                tfdEdificio.setText(aula.getEdificio());
                tfdPiano.setText(String.valueOf(aula.getPiano()));
                tfdCapienza.setText(String.valueOf(aula.getCapienza()));
                tfdCodice.setEditable(false);
            }
        });
        tfdEdificio.focusedProperty().addListener((osservato, prima, attivo) -> {
            if (prima && !attivo) {
                tfdEdificio.setText(normalizzaEdificio(tfdEdificio.getText()));
            }
        });

        
    }

    /**
     * @brief Ricarica la lista completa delle aule non eliminate
     * (GestoreAule.getAule).
     */
    public void aggiorna() {
        svuotaForm();
        mostraAule(gestore.getAule());
    }

    /**
     * @brief Cerca le aule con il criterio scelto in cmbCriterio e il valore
     * inserito.
     *
     * Chiama cercaPerNome, cercaPerCodice o cercaPerCapienzaMinima. Prima di
     * mostrare i risultati svuota il form, perché la nuova lista toglie la
     * selezione dalla tabella. Se non ci sono risultati lo comunica con
     * Avvisi.mostraInfo.     
     */
    @FXML
    private void cercaAule() {
        Criterio criterio = cmbCriterio.getValue();
        String valore = tfdValoreRicerca.getText();
        List<Aula> risultato = new ArrayList<>();
        try {
            if (criterio == Criterio.NOME) {
                risultato = gestore.cercaPerNome(valore);
            } else if (criterio == Criterio.CODICE) {
                Aula trovata = gestore.cercaPerCodice(valore);
                if (trovata != null) {
                    risultato.add(trovata);
                }
            } else {
                risultato = gestore.cercaPerCapienzaMinima(Integer.parseInt(valore.trim()));
            }
        } catch (NumberFormatException e) {
            Avvisi.mostraErrore(ERRORE_CAPIENZA_MINIMA);
            return;
        } catch (DatiNonValidiException e) {
            Avvisi.mostraErrore(e.getMessage());
            return;
        }
        svuotaForm(); 
        mostraAule(risultato);
        if (risultato.isEmpty()) {
            Avvisi.mostraInfo(NESSUN_RISULTATO);
        }
    }

    /**
     * @brief Svuota la ricerca e mostra di nuovo tutte le aule.
     */
    @FXML
    private void mostraTutte() {
        tfdValoreRicerca.clear();
        aggiorna();

    }

    /**
     * @brief Inserisce una nuova aula con i dati del form.
     */
    @FXML
    private void inserisciAula() {
        if (tblAule.getSelectionModel().getSelectedItem() != null) {
            Avvisi.mostraInfo(INFO_NUOVA_AULA);
            return;
        }
        Aula nuova = leggiForm(tfdCodice.getText().trim());
        if (nuova == null) {
            return;
        }
        try {
            gestore.aggiungi(nuova);
            aggiorna();
            Avvisi.mostraInfo(ESITO_INSERIMENTO);
        } catch (DatiNonValidiException | DuplicatoException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }

    }

    /**
     * @brief Modifica l'aula selezionata con i dati del form.
     * 
     * Il codice non si modifica: nuoviDati è costruito con il codice dell'aula
     * selezionata e con i valori degli altri campi del form.
     *
     * Controlla prima i nuovi dati con GestoreAule.verificaModifica. Se l'aula
     * ha prenotazioni non concluse (consultazione.getPrenotazioniNonConcluse),
     * le mostra e chiede conferma all'utente prima di chiamare
     * GestoreAule.modifica.
     */
    @FXML
    private void modificaAula() {
        Aula aula = tblAule.getSelectionModel().getSelectedItem();
        if (aula == null) {
            return;
        }
        Aula nuoviDati = leggiForm(aula.getCodice());
        if (nuoviDati == null) {
            return;
        }
        if (aula.getNome().equals(nuoviDati.getNome())
                && aula.getEdificio().equals(nuoviDati.getEdificio())
                && aula.getPiano() == nuoviDati.getPiano()
                && aula.getCapienza() == nuoviDati.getCapienza()) {
            Avvisi.mostraInfo(NESSUNA_MODIFICA);
            return;
        }
        try {
            gestore.verificaModifica(aula, nuoviDati);
            List<Prenotazione> nonConcluse = consultazione.getPrenotazioniNonConcluse(aula);
            if (!nonConcluse.isEmpty()
                    && !Avvisi.chiediConferma(CONFERMA_MODIFICA, nonConcluse)) {
                return;
            }
            gestore.modifica(aula, nuoviDati);
            // L'aula è lo stesso oggetto già contenuto nella tabella.
            // Forziamo il refresh per mostrare subito i valori aggiornati.
            tblAule.refresh();
            svuotaForm();
            mostraAule(gestore.getAule());
            Avvisi.mostraInfo(ESITO_MODIFICA);
        } catch (DatiNonValidiException e) {
            Avvisi.mostraErrore(e.getMessage());
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_SALVATAGGIO + e.getMessage());
        }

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
         Aula aula = tblAule.getSelectionModel().getSelectedItem();
        List<Prenotazione> bloccanti = consultazione.getPrenotazioniNonConcluse(aula);
        if (!bloccanti.isEmpty()) {
            Avvisi.mostraErrore(ERRORE_ELIMINAZIONE, bloccanti);
            return;
        }
        if (!Avvisi.chiediConferma(CONFERMA_ELIMINAZIONE + aula.getCodice() + "?")) {
            return;
        }
        try {
            gestore.elimina(aula);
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
     * @brief Mostra in tblAule le aule ricevute.
     * @param[in] aule le aule da mostrare
     */
    private void mostraAule(List<Aula> aule) {
        tblAule.setItems(FXCollections.observableArrayList(aule));
        tblAule.refresh();

    }

    /**
     * @brief Svuota i campi del form e toglie la selezione dalla tabella.
     *
     * Rende di nuovo modificabile tfdCodice, per l'inserimento di una nuova
     * aula.
     */
    private void svuotaForm() {
        tblAule.getSelectionModel().clearSelection();
        tfdCodice.clear();
        tfdNome.clear();
        tfdEdificio.clear();
        tfdPiano.clear();
        tfdCapienza.clear();
        tfdCodice.setEditable(true);

    }
     /**
     * @brief Crea un'aula con i dati del form.
     *
     * Toglie gli spazi iniziali e finali dai testi e converte piano e
     * capienza. Se la conversione non riesce mostra l'errore e restituisce
     * null. Gli altri controlli sono svolti da GestoreAule.
     *
     * @param[in] codice il codice da usare: quello del form in inserimento,
     * quello dell'aula selezionata in modifica
     * @return l'aula con i dati del form, oppure null se piano o capienza non
     * sono numeri interi
     */
    private Aula leggiForm(String codice) {
        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(tfdPiano.getText().trim());
        } catch (NumberFormatException e) {
            Avvisi.mostraErrore(ERRORE_PIANO);
            return null;
        }
        try {
            capienza = Integer.parseInt(tfdCapienza.getText().trim());
        } catch (NumberFormatException e) {
            Avvisi.mostraErrore(ERRORE_CAPIENZA);
            return null;
        }
        String edificio = normalizzaEdificio(tfdEdificio.getText());
        tfdEdificio.setText(edificio);
        return new Aula(codice, tfdNome.getText().trim(), edificio, piano, capienza);
    }

    /**
     * @brief Completa il prefisso dell'edificio inserito dall'utente.
     *
     * Accetta sia "I" sia "Edificio I" e restituisce sempre il formato
     * uniforme "Edificio I".
     */
    private String normalizzaEdificio(String edificio) {
        String valore = edificio == null ? "" : edificio.trim();
        if (valore.regionMatches(true, 0, "Edificio", 0, "Edificio".length())) {
            String resto = valore.substring("Edificio".length()).trim();
            return resto.isEmpty() ? "Edificio" : "Edificio " + resto;
        }
        return valore.isEmpty() ? "" : "Edificio " + valore;
    }
}

    


