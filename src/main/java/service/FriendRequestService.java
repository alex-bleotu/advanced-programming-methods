package service;

import domain.CererePrietenie;
import domain.FriendRequestStatus;
import domain.User;
import exception.EntityNotFoundException;
import exception.ValidationException;
import repository.Repository;
import utils.observer.AbstractObservable;
import utils.observer.EventType;
import utils.observer.EntityChangeEvent;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Sends friend requests and applies the answers of the recipients.
 */
public class FriendRequestService extends AbstractObservable<EntityChangeEvent> {

    private final Repository<Long, CererePrietenie> requestRepository;

    private final Repository<Long, User> userRepository;

    private final FriendshipService friendshipService;

    /**
     * Creates the service.
     *
     * @param requestRepository the storage of the requests
     * @param userRepository the storage of the users
     * @param friendshipService the service that saves the friendship of an approved request
     */
    public FriendRequestService(
        Repository<Long, CererePrietenie> requestRepository,
        Repository<Long, User> userRepository,
        FriendshipService friendshipService
    ) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.friendshipService = friendshipService;
    }

    /**
     * Sends a friend request with the status PENDING.
     *
     * @param fromId the id of the sender
     * @param toId the id of the recipient
     * @return the saved request
     * @throws IllegalArgumentException if an id is null
     * @throws EntityNotFoundException if a user does not exist
     * @throws ValidationException if the users are the same, already friends, or a PENDING request exists
     *     between them in any direction
     */
    public CererePrietenie sendRequest(Long fromId, Long toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Select the current user and the user to invite");
        }

        if (fromId.equals(toId)) {
            throw new ValidationException("A user cannot send a friend request to himself");
        }

        userRepository.getOrThrow(fromId);
        userRepository.getOrThrow(toId);

        if (friendshipService.areFriends(fromId, toId)) {
            throw new ValidationException("The users are already friends");
        }

        boolean hasPending = !requestRepository.findAll(request -> isPendingBetween(request, fromId, toId)).isEmpty();

        if (hasPending) {
            throw new ValidationException("A pending friend request already exists between the users");
        }

        CererePrietenie saved = requestRepository.save(new CererePrietenie(
            null,
            fromId,
            toId,
            FriendRequestStatus.PENDING,
            LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)
        ));
        notifyObservers(new EntityChangeEvent(EventType.ADD, saved));

        return saved;
    }

    /**
     * Approves or rejects a request. An approved request also saves the friendship.
     *
     * @param requestId the id of the request
     * @param responderId the id of the user who answers
     * @param isApproved true to approve, false to reject
     * @return the request with its new status
     * @throws IllegalArgumentException if an id is null
     * @throws EntityNotFoundException if the request does not exist
     * @throws ValidationException if the responder is not the recipient or the request was already answered
     */
    public CererePrietenie respond(Long requestId, Long responderId, boolean isApproved) {
        if (requestId == null || responderId == null) {
            throw new IllegalArgumentException("Select the current user and a request");
        }

        CererePrietenie request = requestRepository.getOrThrow(requestId);

        if (!request.getTo().equals(responderId)) {
            throw new ValidationException("Only the recipient can answer a friend request");
        }

        if (request.getStatus() != FriendRequestStatus.PENDING) {
            throw new ValidationException("The friend request was already answered");
        }

        FriendRequestStatus newStatus = isApproved ? FriendRequestStatus.APPROVED : FriendRequestStatus.REJECTED;

        if (isApproved) {
            friendshipService.addFriendship(request.getFrom(), request.getTo());
        }

        CererePrietenie answered = request.withStatus(newStatus);

        if (requestRepository.update(answered) != null) {
            throw new EntityNotFoundException("No entity with id " + requestId);
        }

        notifyObservers(new EntityChangeEvent(EventType.UPDATE, answered));

        return answered;
    }

    /**
     * Lists the requests received by a user, in any status.
     *
     * @param userId the id of the recipient
     * @return the requests ordered by id, with the name of each sender
     * @throws IllegalArgumentException if the id is null
     * @throws EntityNotFoundException if the user does not exist
     */
    public List<ReceivedRequest> getReceivedRequests(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Select the current user");
        }

        userRepository.getOrThrow(userId);

        return requestRepository.findAll(request -> request.getTo().equals(userId)).stream()
            .map(request -> {
                User sender = userRepository.getOrThrow(request.getFrom());

                return new ReceivedRequest(
                    request.getId(),
                    sender.getFirstName() + " " + sender.getLastName(),
                    request.getStatus(),
                    request.getDate()
                );
            })
            .collect(Collectors.toList());
    }

    private boolean isPendingBetween(CererePrietenie request, Long firstUserId, Long secondUserId) {
        boolean isSameDirection = request.getFrom().equals(firstUserId) && request.getTo().equals(secondUserId);
        boolean isOppositeDirection = request.getFrom().equals(secondUserId) && request.getTo().equals(firstUserId);

        return request.getStatus() == FriendRequestStatus.PENDING && (isSameDirection || isOppositeDirection);
    }
}
