package validator;

import domain.User;
import exception.ValidationException;

public class UserValidator implements Validator<User> {

    private static final int MAX_NAME_LENGTH = 50;

    private static final String CONTROL_CHARACTER_PATTERN = ".*\\p{Cntrl}.*";

    @Override
    public void validate(User user) {
        StringBuilder errors = new StringBuilder();

        validateName("First name", user.getFirstName(), errors);
        validateName("Last name", user.getLastName(), errors);

        if (errors.length() > 0) {
            throw new ValidationException(errors.toString().trim());
        }
    }

    private void validateName(String label, String name, StringBuilder errors) {
        if (name == null || name.isBlank()) {
            errors.append(label).append(" must not be empty\n");
        } else if (name.matches(CONTROL_CHARACTER_PATTERN)) {
            errors.append(label).append(" must not contain control characters\n");
        } else if (name.length() > MAX_NAME_LENGTH) {
            errors.append(label).append(" must have at most ").append(MAX_NAME_LENGTH).append(" characters\n");
        }
    }
}
