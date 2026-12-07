/**
 * @file FinestraPrincipaleView.java
 * @brief Vista della finestra principale con le schede dell'applicazione.
 */
package gui;

import java.util.function.Consumer;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * @brief Finestra principale dell'applicazione.
 *
 * Raccoglie le viste in quattro schede: Aule, Docenti, Prenotazioni e Aule disponibili. 
 * Il form di inserimento di una prenotazione non è una scheda: si apre dalla scheda Prenotazioni o dalla scheda Aule disponibili.
 */
public class FinestraPrincipaleView {

    /**
     * @brief Le schede della finestra principale.
     */
    public enum Scheda {
        AULE, DOCENTI, PRENOTAZIONI, DISPONIBILITA
    }

    private TabPane root;
    private Tab tabAule;
    private Tab tabDocenti;
    private Tab tabPrenotazioni;
    private Tab tabDisponibilita;

    /**
     * @brief Crea le schede e vi inserisce le viste ricevute.
     * @param[in] auleView vista per la gestione delle aule
     * @param[in] docentiView vista per la gestione dei docenti
     * @param[in] prenotazioniView vista per la consultazione delle prenotazioni
     * @param[in] disponibilitaView vista per la ricerca delle aule disponibili
     */
    public FinestraPrincipaleView(AuleView auleView,DocentiView docentiView,PrenotazioniView prenotazioniView,DisponibilitaView disponibilitaView) {
        
    }

    /**
     * @brief Restituisce il nodo radice da usare nella Scene.
     * @return il contenitore delle schede
     */
    public TabPane getRoot() {
        return root;
    }

    /**
     * @brief Registra l'azione da eseguire quando l'utente cambia scheda.
     * @param[in] azione riceve la scheda appena selezionata
     */
    public void setOnCambioScheda(Consumer<Scheda> azione) {
        
    }
}
