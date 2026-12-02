package gui.controller;

import domain.FriendRequestStatus;
import domain.User;
import gui.GuiGuard;
import gui.MessageAlert;
import gui.Pager;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import service.FriendRequestService;
import service.FriendshipService;
import service.ReceivedRequest;
import service.UserService;
import utils.observer.EntityChangeEvent;
import utils.observer.Observer;
import utils.paging.Page;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller of the main window: users, friends of the current user and the requests it received.
 */
public class MainController implements Observer<EntityChangeEvent> {

    private static final String EDIT_VIEW = "/gui/view/edit-user.fxml";

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Long> userIdColumn;

    @FXML
    private TableColumn<User, String> userFirstNameColumn;

    @FXML
    private TableColumn<User, String> userLastNameColumn;

    @FXML
    private Label userPageLabel;

    @FXML
    private Button userPreviousButton;

    @FXML
    private Button userNextButton;

    @FXML
    private Label currentUserLabel;

    @FXML
    private TableView<User> friendTable;

    @FXML
    private TableColumn<User, Long> friendIdColumn;

    @FXML
    private TableColumn<User, String> friendFirstNameColumn;

    @FXML
    private TableColumn<User, String> friendLastNameColumn;

    @FXML
    private Label friendPageLabel;

    @FXML
    private Button friendPreviousButton;

    @FXML
    private Button friendNextButton;

    @FXML
    private TableView<ReceivedRequest> requestTable;

    @FXML
    private TableColumn<ReceivedRequest, String> requestSenderColumn;

    @FXML
    private TableColumn<ReceivedRequest, FriendRequestStatus> requestStatusColumn;

    @FXML
    private TableColumn<ReceivedRequest, String> requestDateColumn;

    @FXML
    private ComboBox<User> inviteComboBox;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    private final ObservableList<User> friends = FXCollections.observableArrayList();

    private final ObservableList<ReceivedRequest> requests = FXCollections.observableArrayList();

    private final ObservableList<User> allUsers = FXCollections.observableArrayList();

    private UserService userService;

    private FriendshipService friendshipService;

    private FriendRequestService friendRequestService;

    private Pager userPager;

    private Pager friendPager;

    private User currentUser;

    /**
     * Gives the controller its services, registers it as observer and loads the first data.
     *
     * @param users the user service
     * @param friendships the friendship service
     * @param friendRequests the friend request service
     * @param pageSize the number of rows on a page
     */
    public void setServices(
        UserService users,
        FriendshipService friendships,
        FriendRequestService friendRequests,
        int pageSize
    ) {
        this.userService = users;
        this.friendshipService = friendships;
        this.friendRequestService = friendRequests;
        this.userPager = new Pager(pageSize);
        this.friendPager = new Pager(pageSize);

        userService.addObserver(this);
        friendRequestService.addObserver(this);

        GuiGuard.run(this::reloadAll);
    }

    @FXML
    private void initialize() {
        userIdColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getId()));
        userFirstNameColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getFirstName()));
        userLastNameColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getLastName()));
        friendIdColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getId()));
        friendFirstNameColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getFirstName()));
        friendLastNameColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getLastName()));
        requestSenderColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().senderName()));
        requestStatusColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().status()));
        requestDateColumn.setCellValueFactory(
            cell -> new ReadOnlyObjectWrapper<>(cell.getValue().date().toString().replace('T', ' '))
        );

        userTable.setItems(users);
        friendTable.setItems(friends);
        requestTable.setItems(requests);
        inviteComboBox.setItems(allUsers);

        userTable.getSelectionModel().selectedItemProperty().addListener((observable, previous, selected) -> {
            if (selected != null && !selected.equals(currentUser)) {
                currentUser = selected;
                friendPager.reset();
                GuiGuard.run(this::reloadCurrentUserData);
            }
        });
    }

    @Override
    public void update(EntityChangeEvent event) {
        GuiGuard.run(this::reloadAll);
    }

    @FXML
    private void handleAddUser() {
        showEditDialog(null);
    }

    @FXML
    private void handleEditUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            MessageAlert.showErrorMessage(null, "No selection", "Select a user to edit");

            return;
        }

        showEditDialog(selected);
    }

    @FXML
    private void handleDeleteUser() {
        User selected = userTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            MessageAlert.showErrorMessage(null, "No selection", "Select a user to delete");

            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION,
            "Delete " + selected.getFirstName() + " " + selected.getLastName() + "?",
            ButtonType.YES,
            ButtonType.NO
        );
        confirmation.setHeaderText(null);
        Optional<ButtonType> answer = confirmation.showAndWait();

        if (answer.isPresent() && answer.get() == ButtonType.YES) {
            GuiGuard.run(() -> userService.removeUser(selected.getId()));
        }
    }

    @FXML
    private void handlePreviousUserPage() {
        userPager.previous();
        GuiGuard.run(this::reloadUsers);
    }

    @FXML
    private void handleNextUserPage() {
        userPager.next();
        GuiGuard.run(this::reloadUsers);
    }

    @FXML
    private void handlePreviousFriendPage() {
        friendPager.previous();
        GuiGuard.run(this::reloadFriends);
    }

    @FXML
    private void handleNextFriendPage() {
        friendPager.next();
        GuiGuard.run(this::reloadFriends);
    }

    @FXML
    private void handleSendRequest() {
        User invited = inviteComboBox.getValue();

        GuiGuard.run(() -> {
            friendRequestService.sendRequest(
                currentUser == null ? null : currentUser.getId(),
                invited == null ? null : invited.getId()
            );
            MessageAlert.showMessage(null, "Friend request", "The request was sent");
        });
    }

    @FXML
    private void handleApproveRequest() {
        answerSelectedRequest(true);
    }

    @FXML
    private void handleRejectRequest() {
        answerSelectedRequest(false);
    }

    private void answerSelectedRequest(boolean isApproved) {
        ReceivedRequest selected = requestTable.getSelectionModel().getSelectedItem();

        GuiGuard.run(() -> friendRequestService.respond(
            selected == null ? null : selected.requestId(),
            currentUser == null ? null : currentUser.getId(),
            isApproved
        ));
    }

    private void showEditDialog(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource(EDIT_VIEW));
            Pane root = loader.load();
            Stage dialogStage = new Stage();
            dialogStage.setTitle(user == null ? "Add user" : "Edit user");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(userTable.getScene().getWindow());
            dialogStage.setScene(new Scene(root));

            EditUserController controller = loader.getController();
            controller.setService(userService, dialogStage, user);
            dialogStage.showAndWait();
        } catch (IOException exception) {
            MessageAlert.showErrorMessage(null, "Cannot open the window", "Cannot load " + EDIT_VIEW);
        }
    }

    private void reloadAll() {
        reloadUsers();
        allUsers.setAll(userService.getAll());
    }

    private void reloadUsers() {
        Page<User> page = userService.getPage(userPager.getPageNumber(), userPager.getPageSize());

        if (userPager.update(page.getTotalNumberOfElements())) {
            page = userService.getPage(userPager.getPageNumber(), userPager.getPageSize());
        }

        users.setAll(page.getElementsOnPage());
        userPageLabel.setText(userPager.getLabel());
        userPreviousButton.setDisable(!userPager.hasPrevious());
        userNextButton.setDisable(!userPager.hasNext());

        if (currentUser != null) {
            currentUser = userService.findUser(currentUser.getId()).orElse(null);
        }

        users.stream()
            .filter(user -> user.equals(currentUser))
            .findFirst()
            .ifPresent(user -> userTable.getSelectionModel().select(user));

        reloadCurrentUserData();
    }

    private void reloadCurrentUserData() {
        if (currentUser == null) {
            currentUserLabel.setText("Current user: none");
            friends.clear();
            requests.clear();
            friendPager.reset();
            friendPageLabel.setText(friendPager.getLabel());
            friendPreviousButton.setDisable(true);
            friendNextButton.setDisable(true);

            return;
        }

        currentUserLabel.setText("Current user: " + currentUser.getFirstName() + " " + currentUser.getLastName());
        reloadFriends();
        requests.setAll(friendRequestService.getReceivedRequests(currentUser.getId()));
    }

    private void reloadFriends() {
        if (currentUser == null) {
            return;
        }

        Page<User> page = friendshipService.getFriendsPage(
            currentUser.getId(),
            friendPager.getPageNumber(),
            friendPager.getPageSize()
        );

        if (friendPager.update(page.getTotalNumberOfElements())) {
            page = friendshipService.getFriendsPage(
                currentUser.getId(),
                friendPager.getPageNumber(),
                friendPager.getPageSize()
            );
        }

        friends.setAll(page.getElementsOnPage());
        friendPageLabel.setText(friendPager.getLabel());
        friendPreviousButton.setDisable(!friendPager.hasPrevious());
        friendNextButton.setDisable(!friendPager.hasNext());
    }
}
