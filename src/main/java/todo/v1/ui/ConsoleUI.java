
package todo.v1.ui;

import todo.v1.model.*;
import todo.v1.service.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class ConsoleUI {

    private final AuthService auth;
    private final TaskListService listService;
    private final TaskService taskService;

    private final Scanner scanner = new Scanner(System.in);

    private User currentUser;

    public ConsoleUI(
            AuthService auth,
            TaskListService listService,
            TaskService taskService) {

        this.auth = auth;
        this.listService = listService;
        this.taskService = taskService;
    }

    public void start() {

        System.out.println("=== TODO MANAGEMENT SYSTEM ===");

        while (true) {

            try {
                if (currentUser == null) {
                    guestMenu();
                } else {
                    userMenu();
                }

            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void guestMenu() {

        System.out.println("\n1) Register");
        System.out.println("2) Login");
        System.out.println("0) Exit");

        switch (read("Select an option: ")) {

            case "1" -> {

                String username = read("Username: ");
                String password = read("Password: ");

                User user = auth.register(username, password);

                System.out.println(
                        "Registration successful: " + user.getUsername());
            }

            case "2" -> {

                Optional<User> user = auth.login(
                        read("Username: "),
                        read("Password: ")
                );

                if (user.isPresent()) {
                    currentUser = user.get();
                    System.out.println("Welcome, " + currentUser.getUsername() + "!");
                } else {
                    System.out.println(
                            "Invalid username or password.");
                }
            }

            case "0" -> System.exit(0);

            default -> System.out.println("Invalid option.");
        }
    }

    private void userMenu() {

        System.out.println("\nLogged in as: " + currentUser.getUsername());

        System.out.println("1) Create Task List");
        System.out.println("2) View Task Lists");
        System.out.println("3) Delete Task List");
        System.out.println("4) Add Task");
        System.out.println("5) View Tasks");
        System.out.println("6) Edit Task");
        System.out.println("7) Change Task Status");
        System.out.println("8) Delete Task");
        System.out.println("9) View Overdue Tasks");
        System.out.println("10) Logout");
        System.out.println("0) Exit Application");

        switch (read("Select an option: ")) {

            case "1" -> {

                TaskList list = listService.create(
                        currentUser.getId(),
                        read("Task list name: ")
                );

                System.out.println(
                        "Task list created successfully. ID: " + list.getId());
            }

            case "2" -> showLists();

            case "3" -> {

                long id = readLong("Task list ID: ");

                listService.deleteEmpty(
                        currentUser.getId(), id);

                System.out.println("Task list deleted successfully.");
            }

            case "4" -> addTask();

            case "5" -> showTasks();

            case "6" -> editTask();

            case "7" -> changeStatus();

            case "8" -> deleteTask();

            case "9" -> showOverdue();

            case "10" -> {
                currentUser = null;
                System.out.println("You have been logged out.");
            }

            case "0" -> System.exit(0);

            default -> System.out.println("Invalid option.");
        }
    }

    private void showLists() {

        List<TaskList> all =
                listService.getAll(currentUser.getId());

        if (all.isEmpty()) {
            System.out.println("You don't have any task lists yet.");
            return;
        }

        for (TaskList list : all) {

            long remaining = listService.remainingCount(
                    currentUser.getId(), list.getId());

            System.out.printf(
                    "ID: %d | Name: %s | Remaining: %d%n",
                    list.getId(),
                    list.getName(),
                    remaining
            );
        }
    }

    private void addTask() {

        long listId = readLong("Task list ID: ");

        String title = read("Task title: ");

        Priority priority = readPriority();

        LocalDate dueDate = readDateOptional();

        Task task = taskService.add(
                currentUser.getId(),
                listId,
                title,
                priority,
                dueDate
        );

        System.out.println(
                "Task added successfully. ID: " + task.getId());
    }

    private void showTasks() {

        long listId = readLong("Task list ID: ");

        List<Task> all = taskService.getForList(
                currentUser.getId(), listId);

        if (all.isEmpty()) {
            System.out.println("This task list is empty.");
            return;
        }

        all.forEach(this::printTask);
    }

    private void editTask() {

        long id = readLong("Task ID: ");

        Task old = findTask(id);

        String titleInput = read(
                "New title (leave empty to keep current title): ");

        String title = titleInput.isBlank()
                ? null : titleInput;

        String pInput = read(
                "New priority (1 Low, 2 Medium, 3 High): ");

        Priority priority = pInput.isBlank()
                ? null : Priority.fromInput(pInput);

        String dateInput = read(
                "New due date (yyyy-MM-dd), '-' to remove, empty to keep: ");

        LocalDate dueDate;

        if (dateInput.isBlank()) {
            dueDate = old.getDueDate();
        } else if (dateInput.equals("-")) {
            dueDate = null;
        } else {
            try {
                dueDate = LocalDate.parse(dateInput);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date format. Use yyyy-MM-dd.");
            }
        }

        taskService.edit(
                currentUser.getId(),
                id,
                title,
                priority,
                dueDate
        );

        System.out.println("Task updated successfully.");
    }

    private void changeStatus() {

        long id = readLong("Task ID: ");

        Task task = findTask(id);

        TaskStatus target =
                task.getStatus() == TaskStatus.TODO
                        ? TaskStatus.DONE
                        : TaskStatus.TODO;

        taskService.changeStatus(
                currentUser.getId(), id, target);

        System.out.println("Task status updated successfully.");
    }

    private void deleteTask() {

        long id = readLong("Task ID: ");

        findTask(id);

        String answer = read(
                "Are you sure you want to delete this task? (y/n): ");

        if (answer.equalsIgnoreCase("y")) {

            taskService.delete(currentUser.getId(), id);

            System.out.println("Task deleted successfully.");

        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void showOverdue() {

        List<TaskService.OverdueTask> overdue =
                taskService.overdue(currentUser.getId());

        if (overdue.isEmpty()) {
            System.out.println("You don't have any overdue tasks.");
            return;
        }

        for (TaskService.OverdueTask item : overdue) {

            Task task = item.task();

            System.out.printf(
                    "ID: %d | List: %s | Title: %s | Due: %s%n",
                    task.getId(),
                    item.listName(),
                    task.getTitle(),
                    task.getDueDate()
            );
        }
    }

    private Task findTask(long id) {

        for (TaskList list :
                listService.getAll(currentUser.getId())) {

            for (Task task :
                    taskService.getForList(
                            currentUser.getId(),
                            list.getId())) {

                if (task.getId() == id) {
                    return task;
                }
            }
        }

        throw new IllegalArgumentException("Task not found.");
    }

    private void printTask(Task task) {

        System.out.printf(
                "ID: %d | Title: %s | Priority: %s | Due: %s | Status: %s%n",

                task.getId(),

                task.getTitle(),

                priorityLabel(task.getPriority()),

                task.getDueDate() == null
                        ? "No due date"
                        : task.getDueDate(),

                task.getStatus() == TaskStatus.DONE
                        ? "Done"
                        : "To Do"
        );
    }

    private Priority readPriority() {

        return Priority.fromInput(
                read("Priority (1 Low, 2 Medium, 3 High): ")
        );
    }

    private LocalDate readDateOptional() {

        String value = read(
                "Due date (yyyy-MM-dd) or leave empty: ");

        if (value.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(value);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                    "Invalid date format. Use yyyy-MM-dd.");
        }
    }

    private String priorityLabel(Priority priority) {

        return switch (priority) {

            case LOW -> "Low";

            case MEDIUM -> "Medium";

            case HIGH -> "High";
        };
    }

    private String read(String prompt) {

        System.out.print(prompt);

        return scanner.nextLine().trim();
    }

    private long readLong(String prompt) {

        try {
            return Long.parseLong(read(prompt));

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "ID must be a valid number.");
        }
    }
}
