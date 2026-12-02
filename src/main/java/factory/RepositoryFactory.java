package factory;

import domain.CererePrietenie;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import exception.RepositoryException;
import repository.CererePrietenieDbRepository;
import repository.InMemoryRepository;
import repository.PrietenieDbRepository;
import repository.PrietenieFileRepository;
import repository.Repository;
import repository.UtilizatorDbRepository;
import repository.UtilizatorFileRepository;
import repository.UtilizatorMemoryRepository;
import validator.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

public class RepositoryFactory {

    private static final String TYPE_KEY = "repository.type";

    private static final String USERS_FILE_KEY = "repository.users.file";

    private static final String FRIENDSHIPS_FILE_KEY = "repository.friendships.file";

    private static final String DATABASE_URL_KEY = "db.url";

    private static final String DATABASE_USER_KEY = "db.user";

    private static final String DATABASE_PASSWORD_KEY = "db.password";

    private static final String PAGE_SIZE_KEY = "paging.page.size";

    private static final int DEFAULT_PAGE_SIZE = 5;

    private final Properties properties;

    private final Map<RepositoryType, List<String>> requiredKeys = new EnumMap<>(RepositoryType.class);

    private final Map<RepositoryType, Function<Validator<User>, Repository<Long, User>>> userCreators =
        new EnumMap<>(RepositoryType.class);

    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Tuple<Long, Long>, Friendship>>>
        friendshipCreators = new EnumMap<>(RepositoryType.class);

    private final RepositoryType type;

    public RepositoryFactory(String resourceName) {
        this.properties = loadProperties(resourceName);
        registerCreators();
        this.type = readType();
        requiredKeys.get(type).forEach(this::getRequired);
    }

    public Repository<Long, User> createUtilizatorRepository(Validator<User> validator) {
        return userCreators.get(type).apply(validator);
    }

    public Repository<Tuple<Long, Long>, Friendship> createPrietenieRepository(Validator<Friendship> validator) {
        return friendshipCreators.get(type).apply(validator);
    }

    /**
     * Creates the repository of friend requests.
     *
     * @param validator the validator applied before writing
     * @return the repository, backed by the database
     * @throws RepositoryException if repository.type is not DATABASE
     */
    public Repository<Long, CererePrietenie> createCererePrietenieRepository(Validator<CererePrietenie> validator) {
        if (type != RepositoryType.DATABASE) {
            throw new RepositoryException("Friend requests need " + TYPE_KEY + "=DATABASE");
        }

        return new CererePrietenieDbRepository(
            validator,
            getRequired(DATABASE_URL_KEY),
            getRequired(DATABASE_USER_KEY),
            getRequired(DATABASE_PASSWORD_KEY)
        );
    }

    /**
     * Reads the page size used for paging.
     *
     * @return the page size from paging.page.size, or the default when the key is missing
     * @throws RepositoryException if the value is not a positive integer
     */
    public int getPageSize() {
        String text = properties.getProperty(PAGE_SIZE_KEY);

        if (text == null || text.trim().isEmpty()) {
            return DEFAULT_PAGE_SIZE;
        }

        try {
            int pageSize = Integer.parseInt(text.trim());

            if (pageSize <= 0) {
                throw new RepositoryException("Invalid " + PAGE_SIZE_KEY + " '" + text + "', expected a positive integer");
            }

            return pageSize;
        } catch (NumberFormatException exception) {
            throw new RepositoryException(
                "Invalid " + PAGE_SIZE_KEY + " '" + text + "', expected a positive integer",
                exception
            );
        }
    }

    private void registerCreators() {
        requiredKeys.put(RepositoryType.MEMORY, Collections.emptyList());
        requiredKeys.put(RepositoryType.FILE, Arrays.asList(USERS_FILE_KEY, FRIENDSHIPS_FILE_KEY));
        requiredKeys.put(
            RepositoryType.DATABASE,
            Arrays.asList(DATABASE_URL_KEY, DATABASE_USER_KEY, DATABASE_PASSWORD_KEY)
        );

        userCreators.put(RepositoryType.MEMORY, UtilizatorMemoryRepository::new);
        userCreators.put(
            RepositoryType.FILE,
            validator -> new UtilizatorFileRepository(getRequired(USERS_FILE_KEY), validator)
        );
        userCreators.put(
            RepositoryType.DATABASE,
            validator -> new UtilizatorDbRepository(
                validator,
                getRequired(DATABASE_URL_KEY),
                getRequired(DATABASE_USER_KEY),
                getRequired(DATABASE_PASSWORD_KEY)
            )
        );

        friendshipCreators.put(RepositoryType.MEMORY, InMemoryRepository::new);
        friendshipCreators.put(
            RepositoryType.FILE,
            validator -> new PrietenieFileRepository(getRequired(FRIENDSHIPS_FILE_KEY), validator)
        );
        friendshipCreators.put(
            RepositoryType.DATABASE,
            validator -> new PrietenieDbRepository(
                validator,
                getRequired(DATABASE_URL_KEY),
                getRequired(DATABASE_USER_KEY),
                getRequired(DATABASE_PASSWORD_KEY)
            )
        );
    }

    private Properties loadProperties(String resourceName) {
        Properties loaded = new Properties();

        try (InputStream stream = RepositoryFactory.class.getResourceAsStream("/" + resourceName)) {
            if (stream == null) {
                throw new RepositoryException("Configuration file not found: " + resourceName);
            }

            loaded.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new RepositoryException("Cannot read configuration file " + resourceName, exception);
        }

        return loaded;
    }

    private RepositoryType readType() {
        String text = getRequired(TYPE_KEY);

        try {
            return RepositoryType.valueOf(text.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new RepositoryException(
                "Unknown " + TYPE_KEY + " '" + text + "', expected MEMORY, FILE or DATABASE",
                exception
            );
        }
    }

    private String getRequired(String key) {
        String value = properties.getProperty(key);

        if (value == null || value.trim().isEmpty()) {
            throw new RepositoryException("Missing configuration value: " + key);
        }

        return value.trim();
    }
}
