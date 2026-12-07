/**
 * @file Avvisi.java
 * @brief Finestre di dialogo comuni a tutte le schede.
 */
package gui;

/**
 * @brief Finestre di dialogo comuni a tutte le schede.
 *
 * Raccoglie in un solo punto la creazione degli Alert di JavaFX, così i
 * controller non ripetono lo stesso codice (DRY).
 */
public class Avvisi {

    private Avvisi() {
        
    }

    /**
     * @brief Mostra un messaggio di errore e attende la chiusura.
     * @param[in] messaggio il testo da mostrare, di solito il messaggio
     * dell'eccezione
     */
    public static void mostraErrore(String messaggio) {
        
    }

    /**
     * @brief Mostra un messaggio informativo e attende la chiusura.
     * @param[in] messaggio il testo da mostrare
     */
    public static void mostraInfo(String messaggio) {
        
    }

    /**
     * @brief Chiede all'utente di confermare un'operazione.
     * @param[in] messaggio la domanda da porre
     * @return true se l'utente conferma, false altrimenti
     */
    public static boolean chiediConferma(String messaggio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
