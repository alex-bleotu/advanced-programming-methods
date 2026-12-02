package repository;

import domain.Friendship;
import domain.Tuple;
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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PrietenieDbRepository implements PagingRepository<Tuple<Long, Long>, Friendship> {

    private final Validator<Friendship> validator;

    private final String url;

    private final String user;

    private final String password;

    public PrietenieDbRepository(Validator<Friendship> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a friendship by its pair of user ids.
     *
     * @param id the pair of user ids
     * @return the friendship, or empty if not found
     * @throws IllegalArgumentException if the id is null
     * @throws RepositoryException if the database fails
     */
    @Override
    public Optional<Friendship> findOne(Tuple<Long, Long> id) {
        checkId(id);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id1, id2, friends_from FROM friendships WHERE id1 = ? AND id2 = ?")) {
            statement.setLong(1, id.getLeft());
            statement.setLong(2, id.getRight());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(readFriendship(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the friendship", exception);
        }
    }

    /**
     * Reads all friendships.
     *
     * @return all friendships ordered by user ids
     * @throws RepositoryException if the database fails
     */
    @Override
    public List<Friendship> findAll() {
        List<Friendship> friendships = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT id1, id2, friends_from FROM friendships ORDER BY id1, id2");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                friendships.add(readFriendship(resultSet));
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the friendships", exception);
        }

        return friendships;
    }

    /**
     * Inserts a friendship.
     *
     * @param entity the friendship to insert
     * @return the inserted friendship
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException if the friendship is invalid
     * @throws RepositoryException if the database fails
     */
    @Override
    public Friendship save(Friendship entity) {
        checkEntity(entity);
        validator.validate(entity);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)")) {
            statement.setLong(1, entity.getFirstUserId());
            statement.setLong(2, entity.getSecondUserId());
            statement.setTimestamp(3, Timestamp.valueOf(entity.getDate()));
            statement.executeUpdate();

            return entity;
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("save the friendship", exception);
        }
    }

    /**
     * Deletes a friendship by its pair of user ids.
     *
     * @param id the pair of user ids
     * @return the deleted friendship
     * @throws IllegalArgumentException if the id is null
     * @throws EntityNotFoundException if the friendship does not exist
     * @throws RepositoryException if the database fails
     */
    @Override
    public Friendship delete(Tuple<Long, Long> id) {
        checkId(id);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM friendships WHERE id1 = ? AND id2 = ? RETURNING id1, id2, friends_from")) {
            statement.setLong(1, id.getLeft());
            statement.setLong(2, id.getRight());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new EntityNotFoundException("No entity with id " + id);
                }

                return readFriendship(resultSet);
            }
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("delete the friendship", exception);
        }
    }

    /**
     * Updates the date of a friendship.
     *
     * @param entity the friendship with the new date
     * @return null if updated, the entity if its id does not exist
     * @throws IllegalArgumentException if the entity or its id is null
     * @throws ValidationException if the friendship is invalid
     * @throws RepositoryException if the database fails
     */
    @Override
    public Friendship update(Friendship entity) {
        checkEntity(entity);
        checkId(entity.getId());
        validator.validate(entity);

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?")) {
            statement.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
            statement.setLong(2, entity.getFirstUserId());
            statement.setLong(3, entity.getSecondUserId());

            return statement.executeUpdate() == 0 ? entity : null;
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("update the friendship", exception);
        }
    }

    /**
     * Reads one page of friendships ordered by user ids, with the total count taken on the same connection.
     *
     * @param pageable the page number and the page size
     * @return the page of friendships, empty when it is after the last one
     * @throws IllegalArgumentException if pageable is null
     * @throws RepositoryException if the database fails
     */
    @Override
    public Page<Friendship> findAllOnPage(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("The pageable must not be null");
        }

        List<Friendship> friendships = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            int total = countFriendships(connection);

            try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id1, id2, friends_from FROM friendships ORDER BY id1, id2 LIMIT ? OFFSET ?")) {
                statement.setInt(1, pageable.getPageSize());
                statement.setLong(2, pageable.getOffset());

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        friendships.add(readFriendship(resultSet));
                    }
                }
            }

            return new Page<>(friendships, total);
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the friendships page", exception);
        }
    }

    private int countFriendships(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT count(*) FROM friendships");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();

            return resultSet.getInt(1);
        }
    }

    /**
     * Reads one page of the friends of a user with a single paginated SELECT joined with users.
     * The total count is taken on the same connection.
     *
     * @param userId the id of the user
     * @param pageable the page number and the page size
     * @return the page of friends ordered by id, empty when it is after the last one or the user has no friends
     * @throws IllegalArgumentException if userId or pageable is null
     * @throws RepositoryException if the database fails
     */
    public Page<User> findFriendsOnPage(Long userId, Pageable pageable) {
        if (userId == null || pageable == null) {
            throw new IllegalArgumentException("The user id and the pageable must not be null");
        }

        List<User> friends = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            int total = countFriends(connection, userId);

            try (PreparedStatement statement = connection.prepareStatement(
                "SELECT u.id, u.first_name, u.last_name FROM friendships f "
                    + "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END "
                    + "WHERE f.id1 = ? OR f.id2 = ? ORDER BY u.id LIMIT ? OFFSET ?")) {
                statement.setLong(1, userId);
                statement.setLong(2, userId);
                statement.setLong(3, userId);
                statement.setInt(4, pageable.getPageSize());
                statement.setLong(5, pageable.getOffset());

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        friends.add(new User(
                            resultSet.getLong("id"),
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name")
                        ));
                    }
                }
            }

            return new Page<>(friends, total);
        } catch (SQLException exception) {
            throw SqlExceptionTranslator.translate("read the friends page", exception);
        }
    }

    private int countFriends(Connection connection, Long userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "SELECT count(*) FROM friendships WHERE id1 = ? OR id2 = ?")) {
            statement.setLong(1, userId);
            statement.setLong(2, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();

                return resultSet.getInt(1);
            }
        }
    }

    private Friendship readFriendship(ResultSet resultSet) throws SQLException {
        return new Friendship(
            resultSet.getLong("id1"),
            resultSet.getLong("id2"),
            resultSet.getTimestamp("friends_from").toLocalDateTime()
        );
    }

    private void checkId(Tuple<Long, Long> id) {
        if (id == null || id.getLeft() == null || id.getRight() == null) {
            throw new IllegalArgumentException("The id must not be null");
        }
    }

    private void checkEntity(Friendship entity) {
        if (entity == null) {
            throw new IllegalArgumentException("The entity must not be null");
        }
    }
}
