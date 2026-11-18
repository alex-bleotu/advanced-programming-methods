package service;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.EntityNotFoundException;
import repository.Repository;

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
}
