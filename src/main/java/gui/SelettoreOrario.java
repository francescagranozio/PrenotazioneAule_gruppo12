package gui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.OverrunStyle;
import javafx.geometry.Pos;

/** Valori condivisi dai selettori di ore e minuti dell'interfaccia. */
final class SelettoreOrario {

    private SelettoreOrario() {
    }

    static List<String> ore() {
        return valori(24);
    }

    static List<String> minuti() {
        return valori(60);
    }

    /** Configura sia il menu aperto sia la cella che mostra il valore scelto. */
    static void configura(ComboBox<String> selettore) {
        if (!selettore.getStyleClass().contains("selettore-orario")) {
            selettore.getStyleClass().add("selettore-orario");
        }
        selettore.setCellFactory(menu -> nuovaCella());
        selettore.setButtonCell(nuovaCella());
    }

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

    private static List<String> valori(int dimensione) {
        List<String> valori = new ArrayList<>();
        for (int valore = 0; valore < dimensione; valore++) {
            valori.add(String.format("%02d", valore));
        }
        return valori;
    }
}
