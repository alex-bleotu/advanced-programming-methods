package gui;

import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Shows message dialogs.
 */
public final class MessageAlert {

    private MessageAlert() {
    }

    /**
     * Shows an information dialog and waits for it to close.
     *
     * @param owner the owner window, may be null
     * @param title the title of the dialog
     * @param text the message
     */
    public static void showMessage(Stage owner, String title, String text) {
        show(owner, Alert.AlertType.INFORMATION, title, text);
    }

    /**
     * Shows an error dialog and waits for it to close.
     *
     * @param owner the owner window, may be null
     * @param title the title of the dialog
     * @param text the message
     */
    public static void showErrorMessage(Stage owner, String title, String text) {
        show(owner, Alert.AlertType.ERROR, title, text);
    }

    private static void show(Stage owner, Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}
