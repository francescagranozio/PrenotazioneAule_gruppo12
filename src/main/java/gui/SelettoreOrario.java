package gui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.OverrunStyle;
import javafx.geometry.Pos;

/**
 * @brief Valori e aspetto dei menu di ore e minuti usati nelle schermate
 * DisponibilitaView.fxml e FormPrenotazioneView.fxml.
 *
 * Classe di sole funzioni statiche: non si istanzia.
 */
final class SelettoreOrario {

    private SelettoreOrario() {
    }

    /**
     * @brief Restituisce le ore selezionabili.
     * @return le stringhe da "00" a "23"
     */
    static List<String> ore() {
        return valori(24);
    }

    /**
     * @brief Restituisce i minuti selezionabili.
     * @return le stringhe da "00" a "59"
     */
    static List<String> minuti() {
        return valori(60);
    }

    /**
     * @brief Imposta l'aspetto di un menu di ore o minuti.
     *
     * Configura sia le voci del menu aperto sia la cella che mostra il valore
     * scelto, così il numero resta centrato e non viene troncato.
     *
     * @param[in] selettore il menu da configurare
     * @pre selettore != null
     */
    static void configura(ComboBox<String> selettore) {
        if (!selettore.getStyleClass().contains("selettore-orario")) {
            selettore.getStyleClass().add("selettore-orario");
        }
        selettore.setCellFactory(menu -> nuovaCella());
        selettore.setButtonCell(nuovaCella());
    }

    /**
     * @brief Crea una cella che mostra il valore centrato in larghezza fissa.
     * @return la nuova cella
     */
    private static ListCell<String> nuovaCella() {
        return new ListCell<String>() {
            @Override
            protected void updateItem(String valore, boolean vuota) {
                super.updateItem(valore, vuota);
                setText(null);
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                if (vuota || valore == null) {
                    setGraphic(null);
                } else {
                    Label visual = new Label(valore);
                    visual.setMinWidth(35);
                    visual.setPrefWidth(35);
                    visual.setMaxWidth(35);
                    visual.setAlignment(Pos.CENTER);
                    visual.setWrapText(false);
                    visual.setTextOverrun(OverrunStyle.CLIP);
                    visual.getStyleClass().add("selettore-orario-valore");
                    setGraphic(visual);
                }
                setTextOverrun(OverrunStyle.CLIP);
                setAlignment(Pos.CENTER);
            }
        };
    }

    /**
     * @brief Crea i valori da 0 a dimensione - 1, scritti con due cifre.
     * @param[in] dimensione il numero di valori da creare
     * @return la lista dei valori
     */
    private static List<String> valori(int dimensione) {
        List<String> valori = new ArrayList<>();
        for (int valore = 0; valore < dimensione; valore++) {
            valori.add(String.format("%02d", valore));
        }
        return valori;
    }
}
