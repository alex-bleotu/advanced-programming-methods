package service;

import domain.User;
import exception.EntityNotFoundException;
import repository.PagingRepository;
import repository.Repository;
import utils.observer.AbstractObservable;
import utils.observer.EntityChangeEvent;
import utils.observer.EventType;
import utils.paging.Page;
import utils.paging.Pageable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.BinaryOperator;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class UserService extends AbstractObservable<EntityChangeEvent> {

    private final Repository<Long, User> userRepository;

    private final FriendshipService friendshipService;

    public UserService(Repository<Long, User> userRepository, FriendshipService friendshipService) {
        this.userRepository = userRepository;
        this.friendshipService = friendshipService;
    }

    public User addUser(String firstName, String lastName) {
        User saved = userRepository.save(new User(null, firstName, lastName));
        notifyObservers(new EntityChangeEvent(EventType.ADD, saved));

        return saved;
    }

    public User updateUser(Long id, String firstName, String lastName) {
        User user = new User(id, firstName, lastName);

        if (userRepository.update(user) != null) {
            throw new EntityNotFoundException("No entity with id " + id);
        }

        notifyObservers(new EntityChangeEvent(EventType.UPDATE, user));

        return user;
    }

    /**
     * Finds a user by id.
     *
     * @param id the user id
     * @return the user, or empty if it does not exist
     * @throws IllegalArgumentException if the id is null
     */
    public Optional<User> findUser(Long id) {
        return userRepository.findOne(id);
    }

    public User removeUser(Long id) {
        userRepository.getOrThrow(id);
        friendshipService.removeAllOf(id);

        User removed = userRepository.delete(id);
        notifyObservers(new EntityChangeEvent(EventType.DELETE, removed));

        return removed;
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    /**
     * Tells whether the users can be read page by page.
     *
     * @return true when the repository supports paging
     */
    public boolean isPagingSupported() {
        return userRepository instanceof PagingRepository;
    }

    /**
     * Reads one page of users.
     *
     * @param pageNumber the zero-based page number
     * @param pageSize the number of users on a page
     * @return the page, empty when it is after the last one
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws UnsupportedOperationException if the repository does not support paging
     */
    public Page<User> getPage(int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(userRepository instanceof PagingRepository)) {
            throw new UnsupportedOperationException("Paging needs repository.type=DATABASE");
        }

        return ((PagingRepository<Long, User>) userRepository).findAllOnPage(pageable);
    }

    public List<User> findUsers(Predicate<User> criterion) {
        return findUsers(criterion, Comparator.comparing(User::getLastName).thenComparing(User::getFirstName));
    }

    public List<User> findUsers(Predicate<User> criterion, Comparator<User> order) {
        return userRepository.findAll(criterion).stream().sorted(order).collect(Collectors.toList());
    }

    public List<User> searchUsers(
        String firstNamePrefix,
        String lastName,
        boolean shouldMatchAll,
        boolean shouldInvert,
        boolean isDescending
    ) {
        List<Predicate<User>> conditions = new ArrayList<>();

        if (!firstNamePrefix.isEmpty()) {
            conditions.add(UserCriteria.firstNameStartsWith(firstNamePrefix));
        }

        if (!lastName.isEmpty()) {
            conditions.add(UserCriteria.lastNameEquals(lastName));
        }

        BinaryOperator<Predicate<User>> combiner = shouldMatchAll ? Predicate::and : Predicate::or;
        Predicate<User> criterion = conditions.stream()
            .reduce(combiner)
            .orElseThrow(() -> new IllegalArgumentException("Enter at least one search condition"));

        Comparator<User> order = Comparator.comparing(User::getLastName).thenComparing(User::getFirstName);

        return findUsers(shouldInvert ? criterion.negate() : criterion, isDescending ? order.reversed() : order);
    }

    public List<String> summarize(List<User> users) {
        String names = users.stream()
            .map(user -> user.getFirstName() + " " + user.getLastName())
            .collect(Collectors.joining(", "));
        String countPerLastName = users.stream()
            .collect(Collectors.groupingBy(User::getLastName, TreeMap::new, Collectors.counting()))
            .entrySet().stream()
            .map(entry -> entry.getKey() + "=" + entry.getValue())
            .collect(Collectors.joining(", "));
        String lowest = users.stream().min(Comparator.comparing(User::getId)).map(User::toString).orElse("-");
        String highest = users.stream().max(Comparator.comparing(User::getId)).map(User::toString).orElse("-");
        boolean hasAnyWithFriends = users.stream().anyMatch(user -> friendshipService.hasFriends(user.getId()));
        boolean hasAllWithFriends = users.stream().allMatch(user -> friendshipService.hasFriends(user.getId()));
        boolean hasNoneWithFriends = users.stream().noneMatch(user -> friendshipService.hasFriends(user.getId()));

        return Arrays.asList(
            "Found " + users.stream().count() + " user(s): " + names,
            "Per last name: " + countPerLastName,
            "Lowest id: " + lowest,
            "Highest id: " + highest,
            "Have friends: any " + toAnswer(hasAnyWithFriends)
                + ", all " + toAnswer(hasAllWithFriends)
                + ", none " + toAnswer(hasNoneWithFriends)
        );
    }

    private String toAnswer(boolean value) {
        return value ? "yes" : "no";
    }
}
