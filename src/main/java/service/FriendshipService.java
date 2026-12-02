package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.EntityNotFoundException;
import repository.PagingRepository;
import repository.PrietenieDbRepository;
import repository.Repository;
import utils.paging.Page;
import utils.paging.Pageable;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class FriendshipService {

    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepository;

    private final Repository<Long, User> userRepository;

    public FriendshipService(
        Repository<Tuple<Long, Long>, Friendship> friendshipRepository,
        Repository<Long, User> userRepository
    ) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    public Friendship addFriendship(Long firstUserId, Long secondUserId) {
        userRepository.getOrThrow(firstUserId);
        userRepository.getOrThrow(secondUserId);

        Friendship friendship = new Friendship(
            firstUserId,
            secondUserId,
            LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)
        );
        friendshipRepository.save(friendship);

        return friendship;
    }

    /**
     * Tells whether two users are friends.
     *
     * @param firstUserId the id of one user
     * @param secondUserId the id of the other user
     * @return true when a friendship exists between them, in any order
     * @throws IllegalArgumentException if an id is null
     */
    public boolean areFriends(Long firstUserId, Long secondUserId) {
        if (firstUserId == null || secondUserId == null) {
            throw new IllegalArgumentException("The ids must not be null");
        }

        return friendshipRepository.findOne(Friendship.createId(firstUserId, secondUserId)).isPresent();
    }

    public Friendship updateFriendship(Long firstUserId, Long secondUserId, LocalDateTime date) {
        if (firstUserId == null || secondUserId == null) {
            throw new IllegalArgumentException("The ids must not be null");
        }

        Friendship friendship = new Friendship(firstUserId, secondUserId, date);

        if (friendshipRepository.update(friendship) != null) {
            throw new EntityNotFoundException("No entity with id " + friendship.getId());
        }

        return friendship;
    }

    public Friendship removeFriendship(Long firstUserId, Long secondUserId) {
        if (firstUserId == null || secondUserId == null) {
            throw new IllegalArgumentException("The ids must not be null");
        }

        return friendshipRepository.delete(Friendship.createId(firstUserId, secondUserId));
    }

    public void removeAllOf(Long userId) {
        friendshipRepository.findAll(friendship -> friendship.involves(userId)).stream()
            .map(Friendship::getId)
            .forEach(friendshipRepository::delete);
    }

    public List<Friendship> getAll() {
        return friendshipRepository.findAll();
    }

    public boolean hasFriends(Long userId) {
        return friendshipRepository.findAll().stream().anyMatch(friendship -> friendship.involves(userId));
    }

    public List<User> getFriendsOf(Long userId) {
        userRepository.getOrThrow(userId);

        return friendshipRepository.findAll(friendship -> friendship.involves(userId)).stream()
            .map(friendship -> friendship.getOtherUserId(userId))
            .map(userRepository::getOrThrow)
            .collect(Collectors.toList());
    }

    /**
     * Tells whether the friends can be read page by page.
     *
     * @return true when the repository supports paging
     */
    public boolean isPagingSupported() {
        return friendshipRepository instanceof PrietenieDbRepository;
    }

    /**
     * Reads one page of friendships.
     *
     * @param pageNumber the zero-based page number
     * @param pageSize the number of friendships on a page
     * @return the page, empty when it is after the last one
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws UnsupportedOperationException if the repository does not support paging
     */
    public Page<Friendship> getPage(int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(friendshipRepository instanceof PagingRepository)) {
            throw new UnsupportedOperationException("Paging needs repository.type=DATABASE");
        }

        return ((PagingRepository<Tuple<Long, Long>, Friendship>) friendshipRepository).findAllOnPage(pageable);
    }

    /**
     * Reads one page of the friends of a user.
     *
     * @param userId the id of the user
     * @param pageNumber the zero-based page number
     * @param pageSize the number of friends on a page
     * @return the page, empty when it is after the last one or the user has no friends
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws EntityNotFoundException if the user does not exist
     * @throws UnsupportedOperationException if the repository does not support paging
     */
    public Page<User> getFriendsPage(Long userId, int pageNumber, int pageSize) {
        Pageable pageable = new Pageable(pageNumber, pageSize);

        if (!(friendshipRepository instanceof PrietenieDbRepository)) {
            throw new UnsupportedOperationException("Paging needs repository.type=DATABASE");
        }

        userRepository.getOrThrow(userId);

        return ((PrietenieDbRepository) friendshipRepository).findFriendsOnPage(userId, pageable);
    }
}
