package gui;

import exception.EntityNotFoundException;
import exception.RepositoryException;
import exception.ValidationException;

/**
 * Runs a user action and shows the failures of the application as dialogs.
 */
public final class GuiGuard {

    private GuiGuard() {
    }

    /**
     * Runs an action, showing a specific dialog when it throws an application exception.
     *
     * @param action the action to run
     */
    public static void run(Runnable action) {
        try {
            action.run();
        } catch (ValidationException exception) {
            MessageAlert.showErrorMessage(null, "Invalid data", exception.getMessage());
        } catch (RepositoryException exception) {
            MessageAlert.showErrorMessage(null, "Storage error", exception.getMessage());
        } catch (EntityNotFoundException exception) {
            MessageAlert.showErrorMessage(null, "Not found", exception.getMessage());
        } catch (IllegalArgumentException exception) {
            MessageAlert.showErrorMessage(null, "Invalid input", exception.getMessage());
        }
    }
}
