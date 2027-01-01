# ToDo Management System

A console-based task management application developed in Java using Object-Oriented Programming (OOP) principles and Layered Architecture.

The application allows users to manage personal task lists, organize tasks by priority, set deadlines, and track task completion.

## Features

### User Authentication
- User registration with unique usernames.
- Login and logout functionality.
- Password hashing.
- Input validation and authentication error handling.

### Task List Management
- Create personal task lists.
- View all task lists.
- Delete empty task lists.
- Display the number of remaining tasks.

### Task Management
- Create tasks within task lists.
- View tasks and their details.
- Edit task information.
- Change task completion status.
- Delete tasks.
- Assign priority levels: LOW, MEDIUM, HIGH.
- Set, update, or remove due dates.
- View overdue tasks.

### Validation and Error Handling
- Validate usernames and passwords.
- Prevent duplicate usernames.
- Validate task titles and task list names.
- Validate task IDs, priorities, and dates.
- Prevent unauthorized access to other users' data.
- Handle invalid operations with meaningful error messages.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17+ | Programming language |
| Maven | Build and dependency management |
| Git | Version control |
| GitHub | Source code hosting |
| IntelliJ IDEA | Development environment |

## Architecture

The project follows a Layered Architecture pattern:

```text
+----------------------+
|      Console UI      |
+----------------------+
           |
           v
+----------------------+
|     Service Layer    |
+----------------------+
           |
           v
+----------------------+
|    Repository Layer  |
+----------------------+
           |
           v
+----------------------+
|   In-Memory Storage  |
+----------------------+
```

### Layers

- **Model:** Contains domain entities such as User, Task, and TaskList, along with Priority and TaskStatus enums.
- **Repository:** Defines data access interfaces and their in-memory implementations.
- **Service:** Handles business logic, authentication, task management, and validation.
- **UI:** Provides console menus and handles user interaction.
- **Main:** Initializes dependencies and starts the application.

## Project Structure

```text
ToDo-Project/
│
├── pom.xml
├── README.md
├── .gitignore
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── todo/v1/
    │   │       ├── Main.java
    │   │       │
    │   │       ├── model/
    │   │       │   ├── User.java
    │   │       │   ├── Task.java
    │   │       │   ├── TaskList.java
    │   │       │   ├── Priority.java
    │   │       │   └── TaskStatus.java
    │   │       │
    │   │       ├── repository/
    │   │       │   ├── UserRepository.java
    │   │       │   ├── TaskListRepository.java
    │   │       │   ├── TaskRepository.java
    │   │       │   ├── DataAccessException.java
    │   │       │   └── memory/
    │   │       │       ├── InMemoryUserRepository.java
    │   │       │       ├── InMemoryTaskListRepository.java
    │   │       │       └── InMemoryTaskRepository.java
    │   │       │
    │   │       ├── service/
    │   │       │   ├── PasswordHasher.java
    │   │       │   ├── AuthService.java
    │   │       │   ├── TaskListService.java
    │   │       │   └── TaskService.java
    │   │       │
    │   │       └── ui/
    │   │           └── ConsoleUI.java
    │   │
    │   └── resources/
    │
    └── test/
        └── java/
```

## Application Workflow

1. The application starts through `Main.java`.
2. The user can register or log in.
3. After login, the user accesses the main menu.
4. The user can create and manage task lists.
5. Tasks can be added, edited, completed, or deleted.
6. Users can check overdue tasks.
7. Users can log out or exit the application.

## Task Properties

| Property | Description |
|---|---|
| ID | Unique task identifier |
| Title | Task description |
| Priority | LOW, MEDIUM, HIGH |
| Due Date | Optional deadline (yyyy-MM-dd) |
| Status | TODO or DONE |
| List ID | Associated task list |

## Getting Started

### Prerequisites

- JDK 17 or later
- Apache Maven
- Git

### Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/ToDo-Project.git
cd ToDo-Project
```

### Build the Project

```bash
mvn clean package
```

### Run the Application

Open the project in IntelliJ IDEA and run:

```text
todo.v1.Main
```

Alternatively, if the Maven Exec Plugin is configured:

```bash
mvn exec:java -Dexec.mainClass="todo.v1.Main"
```

## Data Storage

The current version uses in-memory repositories.

Application data is stored in memory and is not persistent. User accounts, task lists, and tasks are lost when the application terminates.

## Future Improvements

- Database integration.
- Persistent data storage.
- Automated unit and integration tests.
- Graphical user interface.
- REST API.
- Task search, filtering, and sorting.
- Reminders and notifications.

## Author

**Project:** ToDo Management System  
**Language:** Java  
**Architecture:** Layered Architecture  
**Build Tool:** Maven

Developed for educational purposes.
