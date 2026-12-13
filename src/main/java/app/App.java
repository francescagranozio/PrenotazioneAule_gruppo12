/**
 * @file App.java
 * @brief Punto di avvio dell'applicazione.
 */
package app;

import gui.Avvisi;
import gui.FinestraPrincipaleController;
import java.io.IOException;
import javafx.scene.image.Image;
import java.time.Clock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Archivio;
import persistence.Persistenza;
import persistence.PersistenzaException;
import persistence.PersistenzaSuFile;
import service.ConsultazionePrenotazioni;
import service.GestoreAule;
import service.GestoreDocenti;
import service.GestorePrenotazioni;

/**
 * @brief Classe principale dell'applicazione di prenotazione delle aule.
 *
 * Estende javafx.application.Application. main() si limita ad avviare il
 * runtime JavaFX; l'avvio vero e proprio avviene in start(), che il runtime
 * JavaFX invoca sul JavaFX Application Thread.
 *
 * App è l'unica classe che conosce l'implementazione concreta
 * PersistenzaSuFile: i gestori ricevono la persistenza tramite l'interfaccia
 * Persistenza.
 */
public class App extends Application {

    /**
     * @brief Percorso del file dell'archivio, nella cartella da cui viene
     * avviata l'applicazione.
     */
    public static final String PERCORSO_FILE = "archivio.dat";
    
    private static final String VISTA_PRINCIPALE = "/gui/FinestraPrincipaleView.fxml";
    private static final String TITOLO = "Prenotazione Aule";
    private static final String ERRORE_CARICAMENTO
            = "Impossibile caricare l'archivio: l'applicazione verrà chiusa senza modificare il file.\n";
    private static final String ERRORE_INTERFACCIA = "Impossibile caricare l'interfaccia grafica.\n";


    /**
     * @brief Avvia l'applicazione.
     *
     * Chiama soltanto launch(args): il runtime JavaFX crea un nuovo oggetto App
     * e ne invoca start(Stage).
     *
     * @param[in] args Argomenti da riga di comando (non usati).
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @brief Carica l'archivio, crea i service e apre la finestra principale.
     *
     * Come nel diagramma di sequenza SD05, esegue nell'ordine: 
     * -# crea l'orologio con Clock.systemDefaultZone() e la persistenza con new
     * PersistenzaSuFile(PERCORSO_FILE); 
     * -# chiama carica(): se il file non esiste ottiene un archivio vuoto; 
     * -# crea ConsultazionePrenotazioni(archivio, orologio), GestoreAule(archivio,
     * persistenza, consultazione), GestoreDocenti(archivio, persistenza,
     * consultazione) e GestorePrenotazioni(archivio, persistenza, orologio); 
     * -# carica FinestraPrincipaleView.fxml con un FXMLLoader, ne ottiene il
     * controller e gli passa i service con inizializza(); 
     * -# imposta la scena con primaryStage.setScene(new Scene(root)), apre la
     * finestra massimizzata con primaryStage.setMaximized(true), così si adatta
     * allo schermo e la barra del titolo resta visibile, e la mostra con
     * primaryStage.show().
     *
     * Se carica() lancia PersistenzaException, mostra l'errore con
     * Avvisi.mostraErrore e chiude l'applicazione con Platform.exit(): non
     * vengono creati i service né la finestra e il file dell'archivio non viene
     * modificato.
     *
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     * @pre primaryStage != null
     * @post Se il caricamento riesce, la finestra principale è visibile e
     * collegata ai service creati.
     * @post Se il caricamento fallisce, l'utente è stato informato e
     * l'applicazione è terminata senza modificare il file dell'archivio.
     */
    @Override
    public void start(Stage primaryStage) {
        Clock orologio = Clock.systemDefaultZone();
        Persistenza persistenza = new PersistenzaSuFile(PERCORSO_FILE);
        Archivio archivio;
        try {
            archivio = persistenza.carica();
        } catch (PersistenzaException e) {
            Avvisi.mostraErrore(ERRORE_CARICAMENTO + e.getMessage());
            Platform.exit();
            return;
        }

        ConsultazionePrenotazioni consultazione = new ConsultazionePrenotazioni(archivio, orologio);
        GestoreAule gestoreAule = new GestoreAule(archivio, persistenza, consultazione);
        GestoreDocenti gestoreDocenti = new GestoreDocenti(archivio, persistenza, consultazione);
        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(archivio, persistenza, orologio);

        FXMLLoader loader = new FXMLLoader(App.class.getResource(VISTA_PRINCIPALE));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            Avvisi.mostraErrore(ERRORE_INTERFACCIA + e.getMessage());
            Platform.exit();
            return;
        }
        FinestraPrincipaleController controller = loader.getController();
        controller.inizializza(gestoreAule, gestoreDocenti, gestorePrenotazioni, consultazione, orologio);

        primaryStage.setTitle(TITOLO);
        primaryStage.getIcons().add(new Image(App.class.getResourceAsStream("/images/logo_unisa.png")));
        primaryStage.setScene(new Scene(root));
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

 }

