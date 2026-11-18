package repository;

import domain.User;
import exception.RepositoryException;
import validator.Validator;

public class UtilizatorFileRepository extends AbstractFileRepository<Long, User> {

    public UtilizatorFileRepository(String fileName, Validator<User> validator) {
        super(fileName, validator);
        load();
    }

    @Override
    protected User assignId(User user) {
        return UserIds.assign(user, findAll());
    }

    @Override
    protected User extractEntity(String line) {
        String[] parts = line.split(";", -1);

        if (parts.length != 3) {
            throw new RepositoryException("Expected 3 fields (id;firstName;lastName) but found " + parts.length);
        }

        try {
            return new User(Long.parseLong(parts[0].trim()), parts[1].trim(), parts[2].trim());
        } catch (NumberFormatException exception) {
            throw new RepositoryException("The id is not a number: " + parts[0], exception);
        }
    }

    @Override
    protected String createEntityAsString(User user) {
        return user.getId() + ";" + user.getFirstName() + ";" + user.getLastName();
    }
}
