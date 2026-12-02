package repository;

import domain.CererePrietenie;
import domain.FriendRequestStatus;
import exception.EntityNotFoundException;
import exception.RepositoryException;
import exception.ValidationException;
import validator.Validator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for the friend_requests table.
 */
public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {

    private static final String COLUMNS = "id, from_id, to_id, status, date";

    private final Validator<CererePrietenie> validator;

    private final String url;

    private final String user;

    private final String password;

    /**
     * Creates the repository.
     *
     * @param validator the validator applied before writing
     * @param url the JDBC url
     * @param user the database user
     * @param password the database password
     */
    public CererePrietenieDbRepository(
        Validator<CererePrietenie> validator,
        String url,
        String user,
        String password
    ) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a friend request by id.
     *
     * @param id the request id
     * @return the request, or empty if not found
     * @throws IllegalArgumentException if the id is null
     * @throws RepositoryException if the database fails
     */
    @Override
    public Optional<CererePrietenie> findOne(Long id) {
        checkId(id);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT " + COLUMNS + " FROM friend_requests WHERE id = ?")) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(readRequest(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the friend request", exception);
        }
    }

    /**
     * Reads all friend requests.
     *
     * @return all requests ordered by id
     * @throws RepositoryException if the database fails
     */
    @Override
    public List<CererePrietenie> findAll() {
        List<CererePrietenie> requests = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT " + COLUMNS + " FROM friend_requests ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                requests.add(readRequest(resultSet));
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the friend requests", exception);
        }

        return requests;
    }

    /**
     * Inserts a friend request, the database generates the id.
     *
     * @param entity the request to insert
     * @return the request with the generated id
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException if the request is invalid
     * @throws RepositoryException if the database fails
     */
    @Override
    public CererePrietenie save(CererePrietenie entity) {
        checkEntity(entity);
        validator.validate(entity);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)",
                 Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, entity.getFrom());
            statement.setLong(2, entity.getTo());
            statement.setString(3, entity.getStatus().name());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RepositoryException("Cannot save the friend request: the database returned no id");
                }

                return new CererePrietenie(
                    keys.getLong("id"),
                    entity.getFrom(),
                    entity.getTo(),
                    entity.getStatus(),
                    entity.getDate()
                );
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("save the friend request", exception);
        }
    }

    /**
     * Deletes a friend request by id.
     *
     * @param id the request id
     * @return the deleted request
     * @throws IllegalArgumentException if the id is null
     * @throws EntityNotFoundException if no request has this id
     * @throws RepositoryException if the database fails
     */
    @Override
    public CererePrietenie delete(Long id) {
        checkId(id);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM friend_requests WHERE id = ? RETURNING " + COLUMNS)) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new EntityNotFoundException("No entity with id " + id);
                }

                return readRequest(resultSet);
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("delete the friend request", exception);
        }
    }

    /**
     * Updates the status of a friend request.
     *
     * @param entity the request with the new status
     * @return null if updated, the entity if its id does not exist
     * @throws IllegalArgumentException if the entity or its id is null
     * @throws ValidationException if the request is invalid
     * @throws RepositoryException if the database fails
     */
    @Override
    public CererePrietenie update(CererePrietenie entity) {
        checkEntity(entity);
        checkId(entity.getId());
        validator.validate(entity);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE friend_requests SET status = ? WHERE id = ?")) {
            statement.setString(1, entity.getStatus().name());
            statement.setLong(2, entity.getId());

            return statement.executeUpdate() == 0 ? entity : null;
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("update the friend request", exception);
        }
    }

    private CererePrietenie readRequest(ResultSet resultSet) throws SQLException {
        return new CererePrietenie(
            resultSet.getLong("id"),
            resultSet.getLong("from_id"),
            resultSet.getLong("to_id"),
            FriendRequestStatus.valueOf(resultSet.getString("status")),
            resultSet.getTimestamp("date").toLocalDateTime()
        );
    }

    private void checkId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("The id must not be null");
        }
    }

    private void checkEntity(CererePrietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity must not be null");
        }
    }
}
