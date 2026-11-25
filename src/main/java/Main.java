import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.SocialNetworkException;
import factory.RepositoryFactory;
import repository.Repository;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;
import validator.FriendshipValidator;
import validator.UserValidator;

public class Main {

    public static void main(String[] arguments) {
        try {
            RepositoryFactory factory = new RepositoryFactory("config.properties");
            Repository<Long, User> userRepository = factory.createUtilizatorRepository(new UserValidator());
            Repository<Tuple<Long, Long>, Friendship> friendshipRepository =
                factory.createPrietenieRepository(new FriendshipValidator());

            FriendshipService friendshipService = new FriendshipService(friendshipRepository, userRepository);
            UserService userService = new UserService(userRepository, friendshipService);
            CommunityService communityService = new CommunityService(userRepository, friendshipRepository);

            new ConsoleUI(userService, friendshipService, communityService, factory.getPageSize()).run();
        } catch (SocialNetworkException exception) {
            System.err.println("The application cannot start: " + exception.getMessage());
        }
    }
}
