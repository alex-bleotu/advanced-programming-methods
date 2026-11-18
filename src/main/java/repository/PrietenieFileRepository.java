package repository;

import domain.Friendship;
import domain.Tuple;
import exception.RepositoryException;
import validator.Validator;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class PrietenieFileRepository extends AbstractFileRepository<Tuple<Long, Long>, Friendship> {

    public PrietenieFileRepository(String fileName, Validator<Friendship> validator) {
        super(fileName, validator);
        load();
    }

    @Override
    protected Friendship extractEntity(String line) {
        String[] parts = line.split(";", -1);

        if (parts.length != 3) {
            throw new RepositoryException("Expected 3 fields (firstUserId;secondUserId;date) but found " + parts.length);
        }

        try {
            return new Friendship(
                Long.parseLong(parts[0].trim()),
                Long.parseLong(parts[1].trim()),
                LocalDateTime.parse(parts[2].trim())
            );
        } catch (NumberFormatException exception) {
            throw new RepositoryException("A user id is not a number", exception);
        } catch (DateTimeParseException exception) {
            throw new RepositoryException("The date is not in ISO format: " + parts[2], exception);
        }
    }

    @Override
    protected String createEntityAsString(Friendship friendship) {
        return friendship.getFirstUserId() + ";" + friendship.getSecondUserId() + ";" + friendship.getDate();
    }
}
