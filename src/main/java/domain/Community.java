package domain;

import java.util.List;

public class Community {

    private final List<User> users;

    private final List<User> longestPath;

    public Community(List<User> users, List<User> longestPath) {
        this.users = users;
        this.longestPath = longestPath;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<User> getLongestPath() {
        return longestPath;
    }

    public int getLongestPathLength() {
        return longestPath.size() - 1;
    }
}
