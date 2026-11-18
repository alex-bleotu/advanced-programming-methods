package repository;

import domain.Entity;
import exception.RepositoryException;
import exception.SocialNetworkException;
import validator.Validator;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {

    private final Path path;

    protected AbstractFileRepository(String fileName, Validator<E> validator) {
        super(validator);
        this.path = Path.of(fileName);
    }

    protected abstract E extractEntity(String line);

    protected abstract String createEntityAsString(E entity);

    @Override
    public E save(E entity) {
        E saved = super.save(entity);
        writeToFile();

        return saved;
    }

    @Override
    public E delete(ID id) {
        E entity = super.delete(id);
        writeToFile();

        return entity;
    }

    @Override
    public E update(E entity) {
        E notUpdated = super.update(entity);

        if (notUpdated == null) {
            writeToFile();
        }

        return notUpdated;
    }

    protected void load() {
        if (!Files.exists(path)) {
            return;
        }

        try (Stream<String> stream = Files.lines(path, StandardCharsets.UTF_8)) {
            List<String> lines = stream.collect(Collectors.toList());

            IntStream.range(0, lines.size())
                .filter(index -> !lines.get(index).trim().isEmpty())
                .forEach(index -> loadLine(lines.get(index), index + 1));
        } catch (IOException exception) {
            throw new RepositoryException("Cannot read file " + path, exception);
        } catch (UncheckedIOException exception) {
            throw new RepositoryException("Cannot read file " + path, exception.getCause());
        }
    }

    private void loadLine(String line, int lineNumber) {
        try {
            super.save(extractEntity(line));
        } catch (SocialNetworkException exception) {
            throw new RepositoryException(
                "Invalid line " + lineNumber + " in " + path + ": " + exception.getMessage(),
                exception
            );
        }
    }

    private void writeToFile() {
        List<String> lines = findAll().stream()
            .map(this::createEntityAsString)
            .collect(Collectors.toList());

        try {
            Path parent = path.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new RepositoryException("Cannot write file " + path, exception);
        }
    }
}
