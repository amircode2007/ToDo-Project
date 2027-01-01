
package todo.v1.repository;

import todo.v1.model.User;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String normalizedUsername);

    Optional<User> findById(long id);

    User save(User user);
}
