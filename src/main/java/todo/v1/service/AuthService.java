
package todo.v1.service;

import todo.v1.model.User;
import todo.v1.repository.UserRepository;

import java.util.Optional;

public class AuthService {

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User register(String username, String password) {

        String normalized = normalize(username);

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(
                    "Username is required.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must be at least 8 characters long.");
        }

        if (users.findByUsername(normalized).isPresent()) {
            throw new IllegalArgumentException(
                    "This username is already registered.");
        }

        User user = new User(
                0,
                normalized,
                PasswordHasher.hash(password)
        );

        return users.save(user);
    }

    public Optional<User> login(
            String username, String password) {

        String normalized = normalize(username);

        return users.findByUsername(normalized)
                .filter(user ->
                        PasswordHasher.matches(
                                password == null ? "" : password,
                                user.getPasswordHash()
                        )
                );
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
