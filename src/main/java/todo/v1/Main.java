
package todo.v1;

import todo.v1.repository.memory.InMemoryUserRepository;
import todo.v1.repository.memory.InMemoryTaskListRepository;
import todo.v1.repository.memory.InMemoryTaskRepository;

import todo.v1.service.AuthService;
import todo.v1.service.TaskListService;
import todo.v1.service.TaskService;

import todo.v1.ui.ConsoleUI;

public class Main {

    public static void main(String[] args) {

        // Repositories
        var userRepository =
                new InMemoryUserRepository();

        var listRepository =
                new InMemoryTaskListRepository();

        var taskRepository =
                new InMemoryTaskRepository();

        // Services
        var authService =
                new AuthService(userRepository);

        var listService =
                new TaskListService(
                        listRepository,
                        taskRepository
                );

        var taskService =
                new TaskService(
                        taskRepository,
                        listService
                );

        // Start application
        ConsoleUI console = new ConsoleUI(
                authService,
                listService,
                taskService
        );

        console.start();
    }
}
