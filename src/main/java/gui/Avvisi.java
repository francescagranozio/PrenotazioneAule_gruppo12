/**
 * @file Avvisi.java
 * @brief Finestre di dialogo comuni a tutte le schede.
 */
package gui;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Region;
import model.Prenotazione;


/**
 * @brief Finestre di dialogo comuni a tutte le schede.
 *
 * Raccoglie in un solo punto la creazione degli Alert di JavaFX, così i
 * controller non ripetono lo stesso codice (DRY). Le varianti con un elenco di
 * prenotazioni aggiungono al messaggio una riga per prenotazione, con data e
 * ora di inizio e fine, aula, docente e attività.

 */
public class Avvisi {
    
    private static final String TITOLO_ERRORE = "Errore";
    private static final String TITOLO_INFO = "Informazione";
    private static final String TITOLO_CONFERMA = "Conferma";
    
    /** Oltre questo numero di righe il testo viene mostrato in un'area con barra di scorrimento. */
    private static final int RIGHE_MASSIME = 15;
    /** Oltre questa lunghezza il testo viene mostrato in un'area con barra di scorrimento. */
    private static final int CARATTERI_MASSIMI = 800;

    /** Formato di data e ora usato nei messaggi e negli elenchi. */
    static final DateTimeFormatter FORMATO_DATA_ORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");


    private Avvisi() {
        //classe con soli metodi statici non va implementata
    }

    /**
     * @brief Mostra un messaggio di errore e attende la chiusura.
     * @param[in] messaggio il testo da mostrare, di solito il messaggio
     * dell'eccezione
     */
    public static void mostraErrore(String messaggio) {
         mostra(Alert.AlertType.ERROR, TITOLO_ERRORE, messaggio);
    }

    /**
     * @brief Mostra un messaggio informativo e attende la chiusura.
     * @param[in] messaggio il testo da mostrare
     */
    public static void mostraInfo(String messaggio) {
        mostra(Alert.AlertType.INFORMATION, TITOLO_INFO, messaggio);
        
    }

    /**
     * @brief Chiede all'utente di confermare un'operazione.
     * @param[in] messaggio la domanda da porre
     * @return true se l'utente conferma, false altrimenti
     */
    public static boolean chiediConferma(String messaggio) {
        Alert alert = crea(Alert.AlertType.CONFIRMATION, TITOLO_CONFERMA, messaggio);
        Optional<ButtonType> risposta = alert.showAndWait();
        return risposta.isPresent() && risposta.get() == ButtonType.OK;

    }
    
    /**
     * @brief Mostra un messaggio di errore seguito da un elenco di
     * prenotazioni.
     * @param[in] messaggio il testo da mostrare prima dell'elenco
     * @param[in] prenotazioni le prenotazioni da elencare, ad esempio quelle
     * che impediscono un'operazione
     */
    public static void mostraErrore(String messaggio, List<Prenotazione> prenotazioni) {
        mostraErrore(messaggio + elenca(prenotazioni));
    }

    /**
     * @brief Chiede conferma mostrando anche un elenco di prenotazioni.
     * @param[in] messaggio la domanda da porre, prima dell'elenco
     * @param[in] prenotazioni le prenotazioni interessate dall'operazione
     * @return true se l'utente conferma, false altrimenti
     */
    public static boolean chiediConferma(String messaggio, List<Prenotazione> prenotazioni) {
        return chiediConferma(messaggio + elenca(prenotazioni));
    }

    /**
     * @brief Descrive una prenotazione in una riga.
     * @param[in] p la prenotazione da descrivere
     * @return data e ora di inizio e fine, aula, docente e attività
     */
    static String descrivi(Prenotazione p) {
        return FORMATO_DATA_ORA.format(p.getInizio()) + " - " + FORMATO_DATA_ORA.format(p.getFine())
                + ", aula " + p.getAula().getCodice()
                + ", " + p.getDocente().getCognome() + " " + p.getDocente().getNome()
                + ", " + p.getTipo() + " " + p.getDenominazione();
    }

    /**
     * @brief Descrive un elenco di prenotazioni, una per riga.
     * @param[in] prenotazioni le prenotazioni da descrivere
     * @return il testo dell'elenco, che inizia con un a capo
     */
    private static String elenca(List<Prenotazione> prenotazioni) {
        StringBuilder testo = new StringBuilder();
        for (Prenotazione p : prenotazioni) {
            testo.append("\n- ").append(descrivi(p));
        }
        return testo.toString();
    }

    /**
     * @brief Crea una finestra di dialogo con il tipo, il titolo e il testo
     * indicati.
     *
     * Se il testo è breve la finestra si adatta alla sua altezza. Se supera
     * RIGHE_MASSIME righe o CARATTERI_MASSIMI caratteri, ad esempio un lungo
     * elenco di prenotazioni in conflitto o una riga con molte date, il testo
     * viene mostrato in un'area di sola lettura con la
     * barra di scorrimento: così la finestra non esce dallo schermo e i
     * pulsanti restano sempre visibili, ma l'elenco è comunque completo.
     *
     * @param[in] tipo il tipo di finestra
     * @param[in] titolo il titolo della finestra
     * @param[in] messaggio il testo da mostrare
     * @return la finestra, non ancora mostrata
     */
    private static Alert crea(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        if (messaggio.split("\n", -1).length > RIGHE_MASSIME
                || messaggio.length() > CARATTERI_MASSIMI) {
            TextArea area = new TextArea(messaggio);
            area.setEditable(false);
            area.setWrapText(true);
            area.setPrefRowCount(RIGHE_MASSIME);
            area.setPrefColumnCount(60);
            alert.getDialogPane().setContent(area);
        } else {
            alert.setContentText(messaggio);
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        }
        alert.setResizable(true);
        return alert;
    }

    /**
     * @brief Mostra una finestra di dialogo e attende la chiusura.
     *
     * @param[in] tipo il tipo di finestra
     * @param[in] titolo il titolo della finestra
     * @param[in] messaggio il testo da mostrare
     */
    private static void mostra(Alert.AlertType tipo, String titolo, String messaggio) {
        crea(tipo, titolo, messaggio).showAndWait();
    }
}


