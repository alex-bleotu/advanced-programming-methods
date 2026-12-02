package gui;

import domain.CererePrietenie;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.RepositoryException;
import factory.RepositoryFactory;
import gui.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import repository.Repository;
import service.FriendRequestService;
import service.FriendshipService;
import service.UserService;
import validator.CererePrietenieValidator;
import validator.FriendshipValidator;
import validator.UserValidator;

import java.io.IOException;

/**
 * Builds the services through the factory and opens the main window.
 */
public class StartApplication extends Application {

    private static final String MAIN_VIEW = "/gui/view/main.fxml";

    @Override
    public void start(Stage primaryStage) {
        try {
            RepositoryFactory factory = new RepositoryFactory("config.properties");
            Repository<Long, User> userRepository = factory.createUtilizatorRepository(new UserValidator());
            Repository<Tuple<Long, Long>, Friendship> friendshipRepository =
                factory.createPrietenieRepository(new FriendshipValidator());
            Repository<Long, CererePrietenie> requestRepository =
                factory.createCererePrietenieRepository(new CererePrietenieValidator());

            FriendshipService friendshipService = new FriendshipService(friendshipRepository, userRepository);
            UserService userService = new UserService(userRepository, friendshipService);
            FriendRequestService friendRequestService =
                new FriendRequestService(requestRepository, userRepository, friendshipService);

            if (!userService.isPagingSupported() || !friendshipService.isPagingSupported()) {
                throw new RepositoryException("The application needs repository.type=DATABASE");
            }

            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource(MAIN_VIEW));
            Pane root = loader.load();
            MainController controller = loader.getController();
            controller.setServices(userService, friendshipService, friendRequestService, factory.getPageSize());

            primaryStage.setTitle("Social network");
            primaryStage.setScene(new Scene(root));
            primaryStage.show();
        } catch (RepositoryException exception) {
            MessageAlert.showErrorMessage(null, "The application cannot start", exception.getMessage());
        } catch (IOException exception) {
            MessageAlert.showErrorMessage(null, "The application cannot start", "Cannot load " + MAIN_VIEW);
        }
    }

    public static void main(String[] arguments) {
        launch(arguments);
    }
}
