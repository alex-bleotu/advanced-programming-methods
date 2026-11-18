package repository;

import exception.RepositoryException;

import java.sql.SQLException;

final class SqlExceptionTranslator {

    private static final String CONNECTION_CLASS = "08";

    private static final String FOREIGN_KEY_VIOLATION = "23503";

    private static final String UNIQUE_VIOLATION = "23505";

    private static final String CHECK_VIOLATION = "23514";

    private static final String NOT_NULL_VIOLATION = "23502";

    private SqlExceptionTranslator() {
    }

    static RepositoryException translate(String action, SQLException exception) {
        String state = exception.getSQLState() == null ? "" : exception.getSQLState();

        if (state.startsWith(CONNECTION_CLASS)) {
            return new RepositoryException(
                "Cannot " + action + ": the database is not reachable, check that the server is running",
                exception
            );
        }

        switch (state) {
            case FOREIGN_KEY_VIOLATION:
                return new RepositoryException(
                    "Cannot " + action + ": it refers to a user that does not exist or is still referenced",
                    exception
                );
            case UNIQUE_VIOLATION:
                return new RepositoryException("Cannot " + action + ": the entry already exists", exception);
            case CHECK_VIOLATION:
                return new RepositoryException(
                    "Cannot " + action + ": the data breaks a rule of the database",
                    exception
                );
            case NOT_NULL_VIOLATION:
                return new RepositoryException("Cannot " + action + ": a required value is missing", exception);
            default:
                return new RepositoryException(
                    "Cannot " + action + ": database error (" + (state.isEmpty() ? "unknown" : state) + ")",
                    exception
                );
        }
    }
}
