package gui.controller;

import domain.User;
import gui.GuiGuard;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserService;

/**
 * Controller of the window that adds or edits a user.
 */
public class EditUserController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    private UserService userService;

    private Stage stage;

    private User user;

    /**
     * Gives the controller what it needs and fills the form.
     *
     * @param service the user service
     * @param dialogStage the window of this controller
     * @param selectedUser the user to edit, null to add a new one
     */
    public void setService(UserService service, Stage dialogStage, User selectedUser) {
        this.userService = service;
        this.stage = dialogStage;
        this.user = selectedUser;

        if (selectedUser != null) {
            firstNameField.setText(selectedUser.getFirstName());
            lastNameField.setText(selectedUser.getLastName());
        }
    }

    @FXML
    private void handleSave() {
        GuiGuard.run(() -> {
            if (user == null) {
                userService.addUser(firstNameField.getText(), lastNameField.getText());
            } else {
                userService.updateUser(user.getId(), firstNameField.getText(), lastNameField.getText());
            }

            stage.close();
        });
    }

    @FXML
    private void handleCancel() {
        stage.close();
    }
}
