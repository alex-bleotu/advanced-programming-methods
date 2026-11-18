package validator;

@FunctionalInterface
public interface Validator<E> {

    void validate(E entity);

    default Validator<E> andThen(Validator<E> other) {
        return entity -> {
            validate(entity);
            other.validate(entity);
        };
    }
}
