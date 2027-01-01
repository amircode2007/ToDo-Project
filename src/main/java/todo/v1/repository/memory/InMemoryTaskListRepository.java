
package todo.v1.repository.memory;

import todo.v1.model.TaskList;
import todo.v1.repository.TaskListRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryTaskListRepository
        implements TaskListRepository {

    private final Map<Long, TaskList> lists =
            new ConcurrentHashMap<>();

    private final AtomicLong ids = new AtomicLong(1);

    @Override
    public Optional<TaskList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwnerId(long ownerId) {

        return lists.values().stream()
                .filter(list -> list.getOwnerId() == ownerId)
                .sorted(Comparator.comparingLong(TaskList::getId))
                .toList();
    }

    @Override
    public boolean existsByOwnerIdAndName(
            long ownerId, String name) {

        return lists.values().stream()
                .anyMatch(list ->
                        list.getOwnerId() == ownerId
                                && list.getName().equals(name));
    }

    @Override
    public TaskList save(TaskList list) {

        TaskList saved;

        if (list.getId() == 0) {
            saved = new TaskList(
                    ids.getAndIncrement(),
                    list.getOwnerId(),
                    list.getName()
            );
        } else {
            saved = list;
        }

        lists.put(saved.getId(), saved);

        return saved;
    }

    @Override
    public void deleteById(long id) {
        lists.remove(id);
    }
}
