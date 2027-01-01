
package todo.v1.service;

import todo.v1.model.*;
import todo.v1.repository.TaskRepository;

import java.time.LocalDate;
import java.util.*;

public class TaskService {

    public record OverdueTask(Task task, String listName) {}

    private final TaskRepository tasks;
    private final TaskListService listService;

    public TaskService(
            TaskRepository tasks,
            TaskListService listService) {

        this.tasks = tasks;
        this.listService = listService;
    }

    // Story 7: Add Task
    public Task add(
            long userId,
            long listId,
            String title,
            Priority priority,
            LocalDate dueDate) {

        listService.requireOwned(userId, listId);

        String clean = validateTitle(title);

        validateDueDate(dueDate);

        if (priority == null) {
            throw new IllegalArgumentException(
                    "Priority is required.");
        }

        Task task = new Task(
                0,
                listId,
                clean,
                priority,
                dueDate,
                TaskStatus.TODO
        );

        return tasks.save(task);
    }

    // Story 8: View Tasks
    public List<Task> getForList(
            long userId, long listId) {

        listService.requireOwned(userId, listId);

        return tasks.findByListId(listId);
    }

    // Story 9: Edit Task
    public Task edit(
            long userId,
            long taskId,
            String title,
            Priority priority,
            LocalDate dueDate) {

        Task task = requireOwnedTask(userId, taskId);

        if (task.getStatus() == TaskStatus.DONE) {
            throw new IllegalStateException(
                    "Completed tasks cannot be edited.");
        }

        String cleanTitle = title == null
                ? task.getTitle()
                : validateTitle(title);

        Priority newPriority = priority == null
                ? task.getPriority()
                : priority;

        validateDueDate(dueDate);

        return tasks.save(
                task.withDetails(
                        cleanTitle,
                        newPriority,
                        dueDate
                )
        );
    }

    // Story 10: Change Status
    public Task changeStatus(
            long userId,
            long taskId,
            TaskStatus newStatus) {

        Task task = requireOwnedTask(userId, taskId);

        if (task.getStatus() == newStatus) {
            throw new IllegalStateException(
                    "Task already has this status.");
        }

        return tasks.save(task.withStatus(newStatus));
    }

    // Story 11: Delete Task
    public void delete(long userId, long taskId) {

        requireOwnedTask(userId, taskId);

        tasks.deleteById(taskId);
    }

    // Story 12: Overdue Tasks
    public List<OverdueTask> overdue(long userId) {

        List<OverdueTask> result = new ArrayList<>();

        for (TaskList list : listService.getAll(userId)) {

            for (Task task : tasks.findByListId(list.getId())) {

                if (task.getStatus() == TaskStatus.TODO
                        && task.getDueDate() != null
                        && task.getDueDate().isBefore(LocalDate.now())) {

                    result.add(
                            new OverdueTask(task, list.getName())
                    );
                }
            }
        }

        result.sort(
                Comparator
                        .comparing((OverdueTask x) ->
                                x.task().getDueDate())
                        .thenComparingLong(x ->
                                x.task().getId())
        );

        return result;
    }

    private Task requireOwnedTask(
            long userId, long taskId) {

        Task task = tasks.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Item not found."));

        listService.requireOwned(userId, task.getListId());

        return task;
    }

    private String validateTitle(String title) {

        String clean = title == null ? "" : title.trim();

        if (clean.isEmpty() || clean.length() > 80) {
            throw new IllegalArgumentException(
                    "Task title must be between 1 and 80 characters.");
        }

        return clean;
    }

    private void validateDueDate(LocalDate date) {

        if (date != null && date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Due date must be today or a future date.");
        }
    }
}
