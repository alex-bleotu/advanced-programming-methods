package validator;

import domain.Friendship;
import exception.ValidationException;

public class FriendshipValidator implements Validator<Friendship> {

    @Override
    public void validate(Friendship friendship) {
        StringBuilder errors = new StringBuilder();

        if (friendship.getFirstUserId() == null || friendship.getSecondUserId() == null) {
            errors.append("A friendship needs two users\n");
        } else if (friendship.getFirstUserId().equals(friendship.getSecondUserId())) {
            errors.append("A user cannot be friend with himself\n");
        }

        if (friendship.getDate() == null) {
            errors.append("The date of the friendship must not be null\n");
        }

        if (errors.length() > 0) {
            throw new ValidationException(errors.toString().trim());
        }
    }
}
