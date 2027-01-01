
package todo.v1.model;

import java.time.LocalDate;

public class Task {

    private final long id;
    private final long listId;
    private final String title;
    private final Priority priority;
    private final LocalDate dueDate;
    private final TaskStatus status;

    public Task(
            long id,
            long listId,
            String title,
            Priority priority,
            LocalDate dueDate,
            TaskStatus status
    ) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public String getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Task withDetails(
            String newTitle,
            Priority newPriority,
            LocalDate newDueDate
    ) {
        return new Task(
                id, listId, newTitle,
                newPriority, newDueDate, status
        );
    }

    public Task withStatus(TaskStatus newStatus) {
        return new Task(
                id, listId, title,
                priority, dueDate, newStatus
        );
    }
    @Override
    public String toString() {
        return "ID: " + id
                + " | Title: " + title
                + " | Priority: " + priority
                + " | Due: " + dueDate
                + " | Status: " + status;
    }
}
