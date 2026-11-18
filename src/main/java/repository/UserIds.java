package repository;

import domain.User;

import java.util.Collection;

final class UserIds {

    private UserIds() {
    }

    static User assign(User user, Collection<User> existing) {
        if (user == null || user.getId() != null) {
            return user;
        }

        Long nextId = existing.stream()
            .map(User::getId)
            .reduce(Long::max)
            .map(maxId -> maxId + 1)
            .orElse(1L);

        return new User(nextId, user.getFirstName(), user.getLastName());
    }
}
