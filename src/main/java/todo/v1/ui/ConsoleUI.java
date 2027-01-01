
package todo.v1.ui;

import todo.v1.model.*;

import java.time.LocalDate;
import java.util.*;

public class ConsoleUI {

    private final Scanner scanner = new Scanner(System.in);

    private final List<User> users = new ArrayList<>();
    private final List<TaskList> lists = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();

    private User currentUser;

    private long userCounter = 1;
    private long listCounter = 1;
    private long taskCounter = 1;

    public void start() {

        while (true) {

            if (currentUser == null) {
                guestMenu();
            } else {
                userMenu();
            }
        }
    }

    private void guestMenu() {

        System.out.println("\n===== TODO APPLICATION =====");
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("0. Exit");

        String choice = read("Choice: ");

        switch (choice) {

            case "1" -> register();

            case "2" -> login();

            case "0" -> System.exit(0);

            default -> System.out.println("Invalid choice!");
        }
    }

    private void register() {

        String username = read("Username: ");
        String password = read("Password: ");

        if (username.isBlank() || password.length() < 8) {
            System.out.println("Invalid username or password!");
            return;
        }

        boolean exists = users.stream()
                .anyMatch(u -> u.getUsername().equals(username));

        if (exists) {
            System.out.println("Username already exists!");
            return;
        }

        User user = new User(
                userCounter++,
                username,
                password
        );

        users.add(user);

        System.out.println("Registration successful!");
    }

    private void login() {

        String username = read("Username: ");
        String password = read("Password: ");

        Optional<User> user = users.stream()
                .filter(u -> u.getUsername().equals(username))
                .filter(u -> u.getPasswordHash().equals(password))
                .findFirst();

        if (user.isPresent()) {

            currentUser = user.get();

            System.out.println("Login successful!");

        } else {

            System.out.println("Invalid credentials!");
        }
    }

    private void userMenu() {

        System.out.println("\n===== MAIN MENU =====");
        System.out.println("1. Create Task List");
        System.out.println("2. View Task Lists");
        System.out.println("3. Delete Task List");
        System.out.println("4. Add Task");
        System.out.println("5. View Tasks");
        System.out.println("6. Edit Task");
        System.out.println("7. Change Task Status");
        System.out.println("8. Delete Task");
        System.out.println("9. View Overdue Tasks");
        System.out.println("10. Logout");
        System.out.println("0. Exit");

        String choice = read("Choice: ");

        switch (choice) {

            case "1" -> createList();

            case "2" -> showLists();

            case "3" -> deleteList();

            case "4" -> addTask();

            case "5" -> showTasks();

            case "6" -> editTask();

            case "7" -> changeStatus();

            case "8" -> deleteTask();

            case "9" -> showOverdueTasks();

            case "10" -> currentUser = null;

            case "0" -> System.exit(0);

            default -> System.out.println("Invalid choice!");
        }
    }

    private void createList() {

        String name = read("List name: ");

        if (name.isBlank()) {
            System.out.println("Name cannot be empty!");
            return;
        }

        boolean exists = lists.stream()
                .anyMatch(l ->
                        l.getOwnerId() == currentUser.getId()
                                && l.getName().equals(name));

        if (exists) {
            System.out.println("List already exists!");
            return;
        }

        TaskList list = new TaskList(
                listCounter++,
                currentUser.getId(),
                name
        );

        lists.add(list);

        System.out.println("List created!");
    }

    private void showLists() {

        List<TaskList> myLists = getMyLists();

        if (myLists.isEmpty()) {
            System.out.println("No lists found.");
            return;
        }

        for (TaskList list : myLists) {

            long remaining = tasks.stream()
                    .filter(t -> t.getListId() == list.getId())
                    .filter(t -> t.getStatus() == TaskStatus.TODO)
                    .count();

            System.out.println(
                    list.getId() + " | "
                            + list.getName()
                            + " | Remaining: " + remaining
            );
        }
    }

    private void deleteList() {

        long id = readLong("List ID: ");

        TaskList list = findList(id);

        if (list == null) {
            System.out.println("List not found!");
            return;
        }

        boolean hasTasks = tasks.stream()
                .anyMatch(t -> t.getListId() == id);

        if (hasTasks) {
            System.out.println("List is not empty!");
            return;
        }

        lists.remove(list);

        System.out.println("List deleted!");
    }

    private void addTask() {

        long listId = readLong("List ID: ");

        if (findList(listId) == null) {
            System.out.println("List not found!");
            return;
        }

        String title = read("Task title: ");

        if (title.isBlank() || title.length() > 80) {
            System.out.println("Invalid title!");
            return;
        }

        Priority priority = readPriority();

        LocalDate date = readDate();

        Task task = new Task(
                taskCounter++,
                listId,
                title,
                priority,
                date,
                TaskStatus.TODO
        );

        tasks.add(task);

        System.out.println("Task added!");
    }

    private void showTasks() {

        long listId = readLong("List ID: ");

        if (findList(listId) == null) {
            System.out.println("List not found!");
            return;
        }

        List<Task> result = tasks.stream()
                .filter(t -> t.getListId() == listId)
                .toList();

        if (result.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        result.forEach(System.out::println);
    }

    private void editTask() {

        long id = readLong("Task ID: ");

        Task old = findTask(id);

        if (old == null) {
            System.out.println("Task not found!");
            return;
        }

        String title = read("New title: ");

        if (title.isBlank() || title.length() > 80) {
            System.out.println("Invalid title!");
            return;
        }

        Priority priority = readPriority();

        LocalDate date = readDate();

        Task updated = new Task(
                old.getId(),
                old.getListId(),
                title,
                priority,
                date,
                old.getStatus()
        );

        tasks.set(tasks.indexOf(old), updated);

        System.out.println("Task updated!");
    }

    private void changeStatus() {

        long id = readLong("Task ID: ");

        Task old = findTask(id);

        if (old == null) {
            System.out.println("Task not found!");
            return;
        }

        TaskStatus status =
                old.getStatus() == TaskStatus.TODO
                        ? TaskStatus.DONE
                        : TaskStatus.TODO;

        Task updated = new Task(
                old.getId(),
                old.getListId(),
                old.getTitle(),
                old.getPriority(),
                old.getDueDate(),
                status
        );

        tasks.set(tasks.indexOf(old), updated);

        System.out.println("Status changed!");
    }

    private void deleteTask() {

        long id = readLong("Task ID: ");

        Task task = findTask(id);

        if (task == null) {
            System.out.println("Task not found!");
            return;
        }

        String answer = read("Confirm deletion? (y/n): ");

        if (answer.equalsIgnoreCase("y")) {

            tasks.remove(task);

            System.out.println("Task deleted!");

        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void showOverdueTasks() {

        LocalDate today = LocalDate.now();

        tasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.TODO)
                .filter(t -> t.getDueDate() != null)
                .filter(t -> t.getDueDate().isBefore(today))
                .filter(t -> findList(t.getListId()) != null)
                .forEach(System.out::println);
    }

    private List<TaskList> getMyLists() {

        return lists.stream()
                .filter(l ->
                        l.getOwnerId() == currentUser.getId())
                .toList();
    }

    private TaskList findList(long id) {

        return lists.stream()
                .filter(l -> l.getId() == id)
                .filter(l ->
                        l.getOwnerId() == currentUser.getId())
                .findFirst()
                .orElse(null);
    }

    private Task findTask(long id) {

        return tasks.stream()
                .filter(t -> t.getId() == id)
                .filter(t -> findList(t.getListId()) != null)
                .findFirst()
                .orElse(null);
    }

    private Priority readPriority() {

        while (true) {

            System.out.println("1. LOW");
            System.out.println("2. MEDIUM");
            System.out.println("3. HIGH");

            String value = read("Priority: ");

            try {
                return Priority.fromInput(value);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid priority!");
            }
        }
    }

    private LocalDate readDate() {

        while (true) {

            String value = read(
                    "Due date (yyyy-MM-dd), empty for none: ");

            if (value.isBlank()) {
                return null;
            }

            try {

                LocalDate date = LocalDate.parse(value);

                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Date cannot be in the past!");
                    continue;
                }

                return date;

            } catch (Exception e) {
                System.out.println("Invalid date format!");
            }
        }
    }

    private String read(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    private long readLong(String message) {

        while (true) {

            try {
                return Long.parseLong(read(message));

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
