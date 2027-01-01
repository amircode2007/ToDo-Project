
package todo.v1.repository;

import todo.v1.model.TaskList;
import java.util.List;
import java.util.Optional;

public interface TaskListRepository {

    Optional<TaskList> findById(long id);

    List<TaskList> findByOwnerId(long ownerId);

    boolean existsByOwnerIdAndName(long ownerId, String name);

    TaskList save(TaskList list);

    void deleteById(long id);
}
