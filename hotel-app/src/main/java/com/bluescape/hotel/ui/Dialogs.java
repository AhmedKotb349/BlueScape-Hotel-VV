package com.bluescape.hotel.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Spinner;

/** Small helpers shared by the screens. */
final class Dialogs {

    private Dialogs() { }

    static void error(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setHeaderText("Cannot do that");
        a.showAndWait();
    }

    static boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setHeaderText("Please confirm");
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Reads a spinner after the user typed in it (the typed text is committed first). */
    static int valueOf(Spinner<Integer> spinner) {
        try {
            spinner.increment(0);
        } catch (RuntimeException ignored) {
            // the old value stays when the typed text is not a number
        }
        return spinner.getValue();
    }
}
