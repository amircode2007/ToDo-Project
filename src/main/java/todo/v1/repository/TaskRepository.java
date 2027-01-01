
package todo.v1.repository;

import todo.v1.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    Optional<Task> findById(long id);

    List<Task> findByListId(long listId);

    Task save(Task task);

    void deleteById(long id);
}
