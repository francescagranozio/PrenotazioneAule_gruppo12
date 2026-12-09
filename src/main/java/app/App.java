/**
 * @file App.java
 * @brief Punto di avvio dell'applicazione.
 */
package app;

import javafx.application.Application;
import javafx.stage.Stage;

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
     * -# imposta la scena con primaryStage.setScene(new Scene(root)) e mostra la finestra con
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
    }
}
