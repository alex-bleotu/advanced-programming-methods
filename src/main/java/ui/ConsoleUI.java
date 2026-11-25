package ui;

import domain.Community;
import domain.Friendship;
import domain.User;
import exception.SocialNetworkException;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class ConsoleUI {

    private static final int CLEAR_LINE_COUNT = 40;

    private final UserService userService;

    private final FriendshipService friendshipService;

    private final CommunityService communityService;

    private final int pageSize;

    private final Scanner scanner = new Scanner(System.in);

    private final Map<String, Runnable> commands = new HashMap<>();

    public ConsoleUI(
        UserService userService,
        FriendshipService friendshipService,
        CommunityService communityService,
        int pageSize
    ) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.pageSize = pageSize;
        this.commands.put("1", this::addUser);
        this.commands.put("2", this::updateUser);
        this.commands.put("3", this::removeUser);
        this.commands.put("4", this::addFriend);
        this.commands.put("5", this::updateFriendship);
        this.commands.put("6", this::removeFriend);
        this.commands.put("7", this::showUsers);
        this.commands.put("8", this::showFriendships);
        this.commands.put("9", this::showCommunityCount);
        this.commands.put("10", this::showMostSociableCommunity);
        this.commands.put("11", this::showFriendsOfUser);
//        this.commands.put("12", this::searchUsers);
    }

    public void run() {
        while (true) {
            clearScreen();
            System.out.println("=== Social Network ===");
            System.out.println("1. Add user");
            System.out.println("2. Update user");
            System.out.println("3. Remove user");
            System.out.println("4. Add friend");
            System.out.println("5. Update friendship");
            System.out.println("6. Remove friend");
            System.out.println("7. Show all users");
            System.out.println("8. Show all friendships");
            System.out.println("9. Show number of communities");
            System.out.println("10. Show most sociable community");
            System.out.println("11. Show friends of a user");
//            System.out.println("12. Search users");
            System.out.println("0. Exit");

            String command = readLine("Choose an option: ");

            if (command == null || command.equals("0")) {
                System.out.println("\nExiting the application.");

                return;
            }

            clearScreen();

            try {
                execute(command);
            } catch (SocialNetworkException | IllegalArgumentException exception) {
                System.out.println("\n" + exception.getMessage());
            }

            waitForEnter();
        }
    }

    private void execute(String command) {
        commands.getOrDefault(command, () -> System.out.println("Invalid option.")).run();
    }

    private void addUser() {
        System.out.println("=== Add user ===");
        String firstName = readLine("First name: ");
        String lastName = readLine("Last name: ");

        User user = userService.addUser(firstName, lastName);
        System.out.println("\nUser " + user + " was added.");
    }

    private void updateUser() {
        System.out.println("=== Update user ===");
        Long id = readId("User ID: ");
        String firstName = readLine("New first name: ");
        String lastName = readLine("New last name: ");

        User user = userService.updateUser(id, firstName, lastName);
        System.out.println("\nUser " + user + " was updated.");
    }

    private void removeUser() {
        System.out.println("=== Remove user ===");
        Long id = readId("User ID: ");

        User user = userService.removeUser(id);
        System.out.println("\nUser " + user + " was removed.");
    }

    private void addFriend() {
        System.out.println("=== Add friend ===");
        Long firstUserId = readId("First user ID: ");
        Long secondUserId = readId("Second user ID: ");

        Friendship friendship = friendshipService.addFriendship(firstUserId, secondUserId);
        System.out.println("\nFriendship " + friendship + " was added.");
    }

    private void updateFriendship() {
        System.out.println("=== Update friendship ===");
        Long firstUserId = readId("First user ID: ");
        Long secondUserId = readId("Second user ID: ");
        String text = readLine("New date (yyyy-MM-ddTHH:mm, empty for now): ");
        LocalDateTime date;

        try {
            date = text.isEmpty() ? LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES) : LocalDateTime.parse(text);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Invalid date: " + text);
        }

        Friendship friendship = friendshipService.updateFriendship(firstUserId, secondUserId, date);
        System.out.println("\nFriendship " + friendship + " was updated.");
    }

    private void removeFriend() {
        System.out.println("=== Remove friend ===");
        Long firstUserId = readId("First user ID: ");
        Long secondUserId = readId("Second user ID: ");

        Friendship friendship = friendshipService.removeFriendship(firstUserId, secondUserId);
        System.out.println("\nFriendship " + friendship + " was removed.");
    }

    private void showUsers() {
        System.out.println("=== Users ===");

        if (userService.isPagingSupported()) {
            browsePages("users", pageNumber -> userService.getPage(pageNumber, pageSize));

            return;
        }

        List<User> users = userService.getAll();

        if (users.isEmpty()) {
            System.out.println("No users.");
        }

        printNumbered(users);
    }

    private void showFriendsOfUser() {
        System.out.println("=== Friends of a user ===");
        Long id = readId("User ID: ");

        if (friendshipService.isPagingSupported()) {
            browsePages("friends", pageNumber -> friendshipService.getFriendsPage(id, pageNumber, pageSize));

            return;
        }

        List<User> friends = friendshipService.getFriendsOf(id);

        if (friends.isEmpty()) {
            System.out.println("No friends.");
        }

        printNumbered(friends);
    }

    private <E> void browsePages(String label, IntFunction<Page<E>> loader) {
        int pageNumber = 0;

        while (true) {
            Page<E> page = loader.apply(pageNumber);
            int totalPages = new Pageable(0, pageSize).getTotalPages(page.getTotalNumberOfElements());

            if (page.getElementsOnPage().isEmpty() && pageNumber > 0 && totalPages > 0) {
                pageNumber = totalPages - 1;

                continue;
            }

            clearScreen();
            System.out.println("=== " + label + " ===");

            if (page.getElementsOnPage().isEmpty()) {
                System.out.println("No " + label + ".");
            }

            printNumbered(page.getElementsOnPage());
            System.out.println("\nPage " + (pageNumber + 1) + " of " + Math.max(totalPages, 1)
                + " (" + page.getTotalNumberOfElements() + " total)");

            String command = readLine("[n] next, [p] previous, [q] back: ");

            if (command == null || command.equalsIgnoreCase("q")) {
                return;
            }

            if (command.equalsIgnoreCase("n") && pageNumber + 1 < totalPages) {
                pageNumber++;
            } else if (command.equalsIgnoreCase("p") && pageNumber > 0) {
                pageNumber--;
            }
        }
    }

    private void showFriendships() {
        System.out.println("=== Friendships ===");

        if (friendshipService.isPagingSupported()) {
            browsePages("friendships", pageNumber -> friendshipService.getPage(pageNumber, pageSize));

            return;
        }

        List<Friendship> friendships = friendshipService.getAll();

        if (friendships.isEmpty()) {
            System.out.println("No friendships.");
        }

        printNumbered(friendships);
    }

    private void searchUsers() {
        System.out.println("=== Search users ===");
        String firstNamePrefix = readLine("First name starts with (empty to skip): ");
        String lastName = readLine("Last name (empty to skip): ");
        long conditionCount = Stream.of(firstNamePrefix, lastName).filter(Predicate.not(String::isEmpty)).count();
        boolean shouldMatchAll = conditionCount < 2 || readLine("Match 1. both conditions 2. any condition: ").equals("1");
        boolean shouldInvert = readLine("Show 1. matching users 2. the other users: ").equals("2");
        boolean isDescending = readLine("Order 1. A-Z 2. Z-A: ").equals("2");

        List<User> users = userService.searchUsers(firstNamePrefix, lastName, shouldMatchAll, shouldInvert, isDescending);

        if (users.isEmpty()) {
            System.out.println("\nNo users found.");
        }

        printNumbered(users);

        if (!users.isEmpty()) {
            System.out.println();
            userService.summarize(users).forEach(System.out::println);
        }
    }

    private void showCommunityCount() {
        System.out.println("=== Number of communities ===");
        System.out.println(communityService.countCommunities());
    }

    private void showMostSociableCommunity() {
        System.out.println("=== Most sociable community ===");
        Community community = communityService.findMostSociableCommunity();
        printNumbered(community.getUsers());

        System.out.println("\nLongest path: " + community.getLongestPathLength());
    }

    private void printNumbered(List<?> items) {
        IntStream.range(0, items.size())
            .mapToObj(index -> (index + 1) + ". " + items.get(index))
            .forEach(System.out::println);
    }

    private Long readId(String prompt) {
        String text = readLine(prompt);

        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid ID: " + text);
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            return null;
        }

        return scanner.nextLine().trim();
    }

    private void waitForEnter() {
        readLine("\nPress Enter to continue...");
    }

    private void clearScreen() {
        System.out.print("\n".repeat(CLEAR_LINE_COUNT));
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }
}
