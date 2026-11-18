package service;

import domain.User;

import java.util.Set;
import java.util.function.Predicate;

public class UserCriteria {

    private UserCriteria() {
    }

    public static Predicate<User> idIn(Set<Long> ids) {
        return user -> ids.contains(user.getId());
    }

    public static Predicate<User> firstNameStartsWith(String prefix) {
        return user -> user.getFirstName().toLowerCase().startsWith(prefix.toLowerCase());
    }

    public static Predicate<User> lastNameEquals(String lastName) {
        return user -> user.getLastName().equalsIgnoreCase(lastName);
    }
}
