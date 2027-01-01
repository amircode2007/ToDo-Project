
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

        System.out.println("=== برنامه مدیریت کارها ===");

        while (true) {

            try {
                if (currentUser == null) {
                    guestMenu();
                } else {
                    userMenu();
                }

            } catch (RuntimeException e) {
                System.out.println("خطا: " + e.getMessage());
            }
        }
    }

    private void guestMenu() {

        System.out.println("\n1) ثبت نام");
        System.out.println("2) ورود");
        System.out.println("0) خروج");

        switch (read("انتخاب: ")) {

            case "1" -> {

                String username = read("نام کاربری: ");
                String password = read("رمز عبور: ");

                User user = auth.register(username, password);

                System.out.println(
                        "ثبت نام موفق بود: " + user.getUsername());
            }

            case "2" -> {

                Optional<User> user = auth.login(
                        read("نام کاربری: "),
                        read("رمز عبور: ")
                );

                if (user.isPresent()) {
                    currentUser = user.get();
                    System.out.println("خوش آمدید!");
                } else {
                    System.out.println(
                            "نام کاربری یا رمز عبور اشتباه است.");
                }
            }

            case "0" -> System.exit(0);

            default -> System.out.println("گزینه نامعتبر است.");
        }
    }

    private void userMenu() {

        System.out.println("\nکاربر: " + currentUser.getUsername());

        System.out.println("1) ایجاد فهرست");
        System.out.println("2) مشاهده فهرست ها");
        System.out.println("3) حذف فهرست");
        System.out.println("4) افزودن کار");
        System.out.println("5) مشاهده کارهای فهرست");
        System.out.println("6) ویرایش کار");
        System.out.println("7) تغییر وضعیت کار");
        System.out.println("8) حذف کار");
        System.out.println("9) کارهای عقب افتاده");
        System.out.println("10) خروج از حساب");
        System.out.println("0) خروج از برنامه");

        switch (read("انتخاب: ")) {

            case "1" -> {

                TaskList list = listService.create(
                        currentUser.getId(),
                        read("نام فهرست: ")
                );

                System.out.println(
                        "فهرست ایجاد شد. ID: " + list.getId());
            }

            case "2" -> showLists();

            case "3" -> {

                long id = readLong("شناسه فهرست: ");

                listService.deleteEmpty(
                        currentUser.getId(), id);

                System.out.println("فهرست حذف شد.");
            }

            case "4" -> addTask();

            case "5" -> showTasks();

            case "6" -> editTask();

            case "7" -> changeStatus();

            case "8" -> deleteTask();

            case "9" -> showOverdue();

            case "10" -> {
                currentUser = null;
                System.out.println("از حساب خارج شدید.");
            }

            case "0" -> System.exit(0);

            default -> System.out.println("گزینه نامعتبر است.");
        }
    }

    private void showLists() {

        List<TaskList> all =
                listService.getAll(currentUser.getId());

        if (all.isEmpty()) {
            System.out.println("هنوز فهرستی ندارید.");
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

        long listId = readLong("شناسه فهرست: ");

        String title = read("عنوان کار: ");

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
                "کار اضافه شد. ID: " + task.getId());
    }

    private void showTasks() {

        long listId = readLong("شناسه فهرست: ");

        List<Task> all = taskService.getForList(
                currentUser.getId(), listId);

        if (all.isEmpty()) {
            System.out.println("این فهرست خالی است.");
            return;
        }

        all.forEach(this::printTask);
    }

    private void editTask() {

        long id = readLong("شناسه کار: ");

        Task old = findTask(id);

        String titleInput = read(
                "عنوان جدید (خالی برای حفظ عنوان فعلی): ");

        String title = titleInput.isBlank()
                ? null : titleInput;

        String pInput = read(
                "اولویت جدید (1 کم، 2 متوسط، 3 زیاد): ");

        Priority priority = pInput.isBlank()
                ? null : Priority.fromInput(pInput);

        String dateInput = read(
                "مهلت جدید yyyy-MM-dd، '-' برای حذف، خالی برای حفظ: ");

        LocalDate dueDate;

        if (dateInput.isBlank()) {
            dueDate = old.getDueDate();
        } else if (dateInput.equals("-")) {
            dueDate = null;
        } else {
            dueDate = LocalDate.parse(dateInput);
        }

        taskService.edit(
                currentUser.getId(),
                id,
                title,
                priority,
                dueDate
        );

        System.out.println("کار ویرایش شد.");
    }

    private void changeStatus() {

        long id = readLong("شناسه کار: ");

        Task task = findTask(id);

        TaskStatus target =
                task.getStatus() == TaskStatus.TODO
                        ? TaskStatus.DONE
                        : TaskStatus.TODO;

        taskService.changeStatus(
                currentUser.getId(), id, target);

        System.out.println("وضعیت تغییر کرد.");
    }

    private void deleteTask() {

        long id = readLong("شناسه کار: ");

        findTask(id);

        String answer = read(
                "از حذف کار مطمئن هستید؟ (y/n): ");

        if (answer.equalsIgnoreCase("y")) {

            taskService.delete(currentUser.getId(), id);

            System.out.println("کار حذف شد.");

        } else {
            System.out.println("حذف لغو شد.");
        }
    }

    private void showOverdue() {

        List<TaskService.OverdueTask> overdue =
                taskService.overdue(currentUser.getId());

        if (overdue.isEmpty()) {
            System.out.println("کار عقب افتاده‌ای ندارید.");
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

        throw new IllegalArgumentException(
                "مورد یافت نشد.");
    }

    private void printTask(Task task) {

        System.out.printf(
                "ID: %d | Title: %s | Priority: %s | Due: %s | Status: %s%n",

                task.getId(),

                task.getTitle(),

                priorityFa(task.getPriority()),

                task.getDueDate() == null
                        ? "بدون مهلت"
                        : task.getDueDate(),

                task.getStatus() == TaskStatus.DONE
                        ? "انجام شده"
                        : "انجام نشده"
        );
    }

    private Priority readPriority() {

        return Priority.fromInput(
                read("اولویت (1 کم، 2 متوسط، 3 زیاد): ")
        );
    }

    private LocalDate readDateOptional() {

        String value = read(
                "مهلت (yyyy-MM-dd) یا خالی: ");

        if (value.isBlank()) {
            return null;
        }

        try {
            return LocalDate.parse(value);

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                    "فرمت تاریخ اشتباه است.");
        }
    }

    private String priorityFa(Priority priority) {

        return switch (priority) {

            case LOW -> "کم";

            case MEDIUM -> "متوسط";

            case HIGH -> "زیاد";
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
                    "شناسه باید عددی باشد.");
        }
    }
}
