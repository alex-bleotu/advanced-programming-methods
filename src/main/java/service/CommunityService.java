package service;

import domain.Community;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.EntityNotFoundException;
import repository.Repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CommunityService {

    private final Repository<Long, User> userRepository;

    private final Repository<Tuple<Long, Long>, Friendship> friendshipRepository;

    public CommunityService(
        Repository<Long, User> userRepository,
        Repository<Tuple<Long, Long>, Friendship> friendshipRepository
    ) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    public int countCommunities() {
        return findCommunities(buildAdjacency()).size();
    }

    public Community findMostSociableCommunity() {
        Map<Long, List<Long>> adjacency = buildAdjacency();
        List<Long> longestPath = findCommunities(adjacency).stream()
            .map(members -> findLongestPath(members, adjacency))
            .max(Comparator.comparingInt(List::size))
            .orElseThrow(() -> new EntityNotFoundException("The network has no users"));
        Set<Long> memberIds = reachableFrom(longestPath.get(0), adjacency);

        return new Community(userRepository.findAll(UserCriteria.idIn(memberIds)), toUsers(longestPath));
    }

    private Map<Long, List<Long>> buildAdjacency() {
        List<User> users = userRepository.findAll();
        Set<Long> userIds = users.stream().map(User::getId).collect(Collectors.toSet());
        Map<Long, List<Long>> neighbours = friendshipRepository.findAll().stream()
            .filter(friendship -> userIds.contains(friendship.getFirstUserId())
                && userIds.contains(friendship.getSecondUserId()))
            .flatMap(friendship -> Stream.of(
                new Tuple<>(friendship.getFirstUserId(), friendship.getSecondUserId()),
                new Tuple<>(friendship.getSecondUserId(), friendship.getFirstUserId())
            ))
            .collect(Collectors.groupingBy(Tuple::getLeft, Collectors.mapping(Tuple::getRight, Collectors.toList())));

        return users.stream().collect(Collectors.toMap(
            User::getId,
            user -> neighbours.getOrDefault(user.getId(), Collections.emptyList()),
            (first, second) -> first,
            LinkedHashMap::new
        ));
    }

    private List<Set<Long>> findCommunities(Map<Long, List<Long>> adjacency) {
        return adjacency.keySet().stream()
            .map(userId -> reachableFrom(userId, adjacency))
            .distinct()
            .collect(Collectors.toList());
    }

    private Set<Long> reachableFrom(Long start, Map<Long, List<Long>> adjacency) {
        Set<Long> reached = new LinkedHashSet<>();
        visit(start, adjacency, reached);

        return reached;
    }

    private void visit(Long userId, Map<Long, List<Long>> adjacency, Set<Long> reached) {
        if (reached.add(userId)) {
            adjacency.get(userId).forEach(neighbour -> visit(neighbour, adjacency, reached));
        }
    }

    private List<Long> findLongestPath(Set<Long> members, Map<Long, List<Long>> adjacency) {
        return members.stream()
            .map(start -> longestPathFrom(Collections.singletonList(start), adjacency))
            .max(Comparator.comparingInt(List::size))
            .orElseThrow(IllegalStateException::new);
    }

    private List<Long> longestPathFrom(List<Long> path, Map<Long, List<Long>> adjacency) {
        Long last = path.get(path.size() - 1);

        return adjacency.get(last).stream()
            .filter(neighbour -> !path.contains(neighbour))
            .map(neighbour -> longestPathFrom(append(path, neighbour), adjacency))
            .max(Comparator.comparingInt(List::size))
            .orElse(path);
    }

    private List<Long> append(List<Long> path, Long userId) {
        return Stream.concat(path.stream(), Stream.of(userId)).collect(Collectors.toList());
    }

    private List<User> toUsers(List<Long> ids) {
        return ids.stream().map(userRepository::getOrThrow).collect(Collectors.toList());
    }
}
