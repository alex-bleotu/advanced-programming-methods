import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.SocialNetworkException;
import exception.ValidationException;
import factory.RepositoryFactory;
import repository.Repository;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;
import validator.FriendshipValidator;
import validator.UserValidator;
import validator.Validator;

public class Main {

    private static final int MAX_NAME_LENGTH = 50;

    public static void main(String[] arguments) {
        try {
            RepositoryFactory factory = new RepositoryFactory("config.properties");
            Validator<User> userValidator = new UserValidator().andThen(user -> {
                if (user.getFirstName().length() > MAX_NAME_LENGTH || user.getLastName().length() > MAX_NAME_LENGTH) {
                    throw new ValidationException("Names must have at most " + MAX_NAME_LENGTH + " characters");
                }
            });
            Repository<Long, User> userRepository = factory.createUtilizatorRepository(userValidator);
            Repository<Tuple<Long, Long>, Friendship> friendshipRepository =
                factory.createPrietenieRepository(new FriendshipValidator());

            FriendshipService friendshipService = new FriendshipService(friendshipRepository, userRepository);
            UserService userService = new UserService(userRepository, friendshipService);
            CommunityService communityService = new CommunityService(userRepository, friendshipRepository);

            new ConsoleUI(userService, friendshipService, communityService).run();
        } catch (SocialNetworkException exception) {
            System.err.println("The application cannot start: " + exception.getMessage());
        }
    }
}
