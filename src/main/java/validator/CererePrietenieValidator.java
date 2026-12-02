package validator;

import domain.CererePrietenie;
import exception.ValidationException;

/**
 * Checks that a friend request has two different users, a status and a date.
 */
public class CererePrietenieValidator implements Validator<CererePrietenie> {

    @Override
    public void validate(CererePrietenie request) {
        StringBuilder errors = new StringBuilder();

        if (request.getFrom() == null || request.getTo() == null) {
            errors.append("A friend request needs a sender and a recipient\n");
        } else if (request.getFrom().equals(request.getTo())) {
            errors.append("A user cannot send a friend request to himself\n");
        }

        if (request.getStatus() == null) {
            errors.append("The status of the friend request must not be null\n");
        }

        if (request.getDate() == null) {
            errors.append("The date of the friend request must not be null\n");
        }

        if (errors.length() > 0) {
            throw new ValidationException(errors.toString().trim());
        }
    }
}
