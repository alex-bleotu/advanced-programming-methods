package domain;

import java.time.LocalDateTime;

/**
 * A friend request sent by a user to another user.
 */
public class CererePrietenie extends Entity<Long> {

    private final Long from;

    private final Long to;

    private final FriendRequestStatus status;

    private final LocalDateTime date;

    /**
     * Creates a friend request.
     *
     * @param id the id of the request, null before it is saved
     * @param from the id of the sender
     * @param to the id of the recipient
     * @param status the current status
     * @param date the moment the request was sent
     */
    public CererePrietenie(Long id, Long from, Long to, FriendRequestStatus status, LocalDateTime date) {
        super(id);
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    public Long getFrom() {
        return from;
    }

    public Long getTo() {
        return to;
    }

    public FriendRequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Copies this request with another status.
     *
     * @param newStatus the status of the copy
     * @return a request with the same id, users and date
     */
    public CererePrietenie withStatus(FriendRequestStatus newStatus) {
        return new CererePrietenie(getId(), from, to, newStatus, date);
    }

    @Override
    public String toString() {
        return getId() + ": " + from + " -> " + to + " " + status + " (" + date + ")";
    }
}
