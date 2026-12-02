package service;

import domain.FriendRequestStatus;

import java.time.LocalDateTime;

/**
 * A friend request received by a user, with the name of the sender ready to display.
 *
 * @param requestId the id of the request
 * @param senderName the full name of the sender
 * @param status the current status of the request
 * @param date the moment the request was sent
 */
public record ReceivedRequest(Long requestId, String senderName, FriendRequestStatus status, LocalDateTime date) {
}
