
package todo.v1.service;

import todo.v1.model.Task;
import todo.v1.model.TaskList;
import todo.v1.model.TaskStatus;
import todo.v1.repository.TaskListRepository;
import todo.v1.repository.TaskRepository;

import java.util.List;

public class TaskListService {

    private final TaskListRepository lists;
    private final TaskRepository tasks;

    public TaskListService(
            TaskListRepository lists,
            TaskRepository tasks) {

        this.lists = lists;
        this.tasks = tasks;
    }

    public TaskList create(long userId, String name) {

        String clean = name == null ? "" : name.trim();

        if (clean.isEmpty() || clean.length() > 40) {
            throw new IllegalArgumentException(
                    "Task list name must be between 1 and 40 characters.");
        }

        if (lists.existsByOwnerIdAndName(userId, clean)) {
            throw new IllegalArgumentException(
                    "This name is already in use.");
        }

        return lists.save(
                new TaskList(0, userId, clean)
        );
    }

    public List<TaskList> getAll(long userId) {
        return lists.findByOwnerId(userId);
    }

    public long remainingCount(long userId, long listId) {

        TaskList list = requireOwned(userId, listId);

        return tasks.findByListId(list.getId())
                .stream()
                .filter(task ->
                        task.getStatus() == TaskStatus.TODO)
                .count();
    }

    public void deleteEmpty(long userId, long listId) {

        TaskList list = requireOwned(userId, listId);

        List<Task> contained =
                tasks.findByListId(list.getId());

        if (!contained.isEmpty()) {
            throw new IllegalStateException(
                    "Only empty task lists can be deleted.");
        }

        lists.deleteById(listId);
    }

    public TaskList requireOwned(long userId, long listId) {

        TaskList list = lists.findById(listId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Item not found."));

        if (list.getOwnerId() != userId) {
            throw new IllegalArgumentException(
                    "Item not found.");
        }

        return list;
    }
}
