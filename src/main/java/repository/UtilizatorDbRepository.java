package repository;

import domain.User;
import exception.EntityNotFoundException;
import exception.RepositoryException;
import exception.ValidationException;
import utils.paging.Page;
import utils.paging.Pageable;
import validator.Validator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizatorDbRepository implements PagingRepository<Long, User> {

    private final Validator<User> validator;

    private final String url;

    private final String user;

    private final String password;

    public UtilizatorDbRepository(Validator<User> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a user by id.
     *
     * @param id the user id
     * @return the user, or empty if not found
     * @throws IllegalArgumentException if the id is null
     * @throws RepositoryException if the database fails
     */
    @Override
    public Optional<User> findOne(Long id) {
        checkId(id);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id, first_name, last_name FROM users WHERE id = ?")) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(readUser(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the user", exception);
        }
    }

    /**
     * Reads all users.
     *
     * @return all users ordered by id
     * @throws RepositoryException if the database fails
     */
    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id, first_name, last_name FROM users ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(readUser(resultSet));
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the users", exception);
        }

        return users;
    }

    /**
     * Inserts a user, the database generates the id.
     *
     * @param entity the user to insert
     * @return the user with the generated id
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException if the user is invalid
     * @throws RepositoryException if the database fails
     */
    @Override
    public User save(User entity) {
        checkEntity(entity);
        validator.validate(entity);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO users (first_name, last_name) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getFirstName());
            statement.setString(2, entity.getLastName());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new RepositoryException("Cannot save the user: the database returned no id");
                }

                return new User(keys.getLong("id"), entity.getFirstName(), entity.getLastName());
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("save the user", exception);
        }
    }

    /**
     * Deletes a user by id.
     *
     * @param id the user id
     * @return the deleted user
     * @throws IllegalArgumentException if the id is null
     * @throws EntityNotFoundException if no user has this id
     * @throws RepositoryException if the database fails
     */
    @Override
    public User delete(Long id) {
        checkId(id);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM users WHERE id = ? RETURNING id, first_name, last_name")) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new EntityNotFoundException("No entity with id " + id);
                }

                return readUser(resultSet);
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("delete the user", exception);
        }
    }

    /**
     * Updates the names of a user.
     *
     * @param entity the user with the new values
     * @return null if updated, the entity if its id does not exist
     * @throws IllegalArgumentException if the entity or its id is null
     * @throws ValidationException if the user is invalid
     * @throws RepositoryException if the database fails
     */
    @Override
    public User update(User entity) {
        checkEntity(entity);
        checkId(entity.getId());
        validator.validate(entity);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?")) {
            statement.setString(1, entity.getFirstName());
            statement.setString(2, entity.getLastName());
            statement.setLong(3, entity.getId());

            return statement.executeUpdate() == 0 ? entity : null;
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("update the user", exception);
        }
    }

    /**
     * Reads one page of users ordered by id, with the total count taken on the same connection.
     *
     * @param pageable the page number and the page size
     * @return the page of users, empty when it is after the last one
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException if the database fails
     */
    @Override
    public Page<User> findAllOnPage(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("The pageable must not be null");
        }

        List<User> users = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            int total = countUsers(connection);

            try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id, first_name, last_name FROM users ORDER BY id LIMIT ? OFFSET ?")) {
                statement.setInt(1, pageable.getPageSize());
                statement.setLong(2, pageable.getOffset());

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        users.add(readUser(resultSet));
                    }
                }
            }

            return new Page<>(users, total);
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the users page", exception);
        }
    }

    private int countUsers(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT count(*) FROM users");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();

            return resultSet.getInt(1);
        }
    }

    private User readUser(ResultSet resultSet) throws SQLException {
        return new User(resultSet.getLong("id"), resultSet.getString("first_name"), resultSet.getString("last_name"));
    }

    private void checkId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("The id must not be null");
        }
    }

    private void checkEntity(User entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity must not be null");
        }
    }
}
