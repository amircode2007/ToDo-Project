
package todo.v1.repository.memory;

import todo.v1.model.Task;
import todo.v1.repository.TaskRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTaskRepository
        implements TaskRepository {

    private final Map<Long, Task> tasks =
            new ConcurrentHashMap<>();

    private final AtomicLong ids = new AtomicLong(1);

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByListId(long listId) {

        return tasks.values().stream()
                .filter(task -> task.getListId() == listId)
                .sorted(Comparator.comparingLong(Task::getId))
                .toList();
    }

    @Override
    public Task save(Task task) {

        Task saved;

        if (task.getId() == 0) {
            saved = new Task(
                    ids.getAndIncrement(),
                    task.getListId(),
                    task.getTitle(),
                    task.getPriority(),
                    task.getDueDate(),
                    task.getStatus()
            );
        } else {
            saved = task;
        }

        tasks.put(saved.getId(), saved);

        return saved;
    }

    @Override
    public void deleteById(long id) {
        tasks.remove(id);
    }
}
