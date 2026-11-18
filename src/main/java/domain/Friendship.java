package domain;

import java.time.LocalDateTime;

public class Friendship extends Entity<Tuple<Long, Long>> {

    private final LocalDateTime date;

    public Friendship(Long firstUserId, Long secondUserId, LocalDateTime date) {
        super(createId(firstUserId, secondUserId));
        this.date = date;
    }

    public static Tuple<Long, Long> createId(Long firstUserId, Long secondUserId) {
        if (firstUserId == null || secondUserId == null || firstUserId <= secondUserId) {
            return new Tuple<>(firstUserId, secondUserId);
        }

        return new Tuple<>(secondUserId, firstUserId);
    }

    public Long getFirstUserId() {
        return getId().getLeft();
    }

    public Long getSecondUserId() {
        return getId().getRight();
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean involves(Long userId) {
        return getFirstUserId().equals(userId) || getSecondUserId().equals(userId);
    }

    public Long getOtherUserId(Long userId) {
        if (getFirstUserId().equals(userId)) {
            return getSecondUserId();
        }

        return getFirstUserId();
    }

    @Override
    public String toString() {
        return getFirstUserId() + " - " + getSecondUserId() + " (since " + date + ")";
    }
}
