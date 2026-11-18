package repository;

import domain.User;
import validator.Validator;

public class UtilizatorMemoryRepository extends InMemoryRepository<Long, User> {

    public UtilizatorMemoryRepository(Validator<User> validator) {
        super(validator);
    }

    @Override
    protected User assignId(User user) {
        return UserIds.assign(user, findAll());
    }
}
