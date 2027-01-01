
package todo.v1.repository.memory;

import todo.v1.model.User;
import todo.v1.repository.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong(1);

    @Override
    public Optional<User> findByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public User save(User user) {

        if (findByUsername(user.getUsername()).isPresent()) {
            throw new DataAccessException("نام کاربری تکراری است.");
        }

        User saved = new User(
                ids.getAndIncrement(),
                user.getUsername(),
                user.getPasswordHash()
        );

        users.put(saved.getId(), saved);

        return saved;
    }
}
