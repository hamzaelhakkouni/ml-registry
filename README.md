# ML Registry API

A REST API for managing Machine Learning models, users, and model evaluations, developed with Java and Spring Boot.

## 1. Project Description

ML Registry is a backend application designed to manage and organize Machine Learning models.

The application provides REST endpoints to:

- Manage users.
- Register and manage Machine Learning models.
- Associate models with their owners.
- Add and manage model evaluations.
- Search and filter models by owner or tag.
- Retrieve paginated results.

## 2. Technologies Used

- **Java 25**
- **Spring Boot 4.2.0**
- **Spring Web MVC** – REST API development
- **Spring Data JPA** – Database access
- **H2 Database** – In-memory database
- **Maven** – Dependency and project management
- **Lombok** – Reduce boilerplate code
- **Postman** – API testing

## 3. Project Architecture

The application follows a layered architecture:

```text
src/main/java/com/inpt/mlregistry/
│
├── config/
│   └── DataLoader.java
│
├── controller/
│   ├── UserController.java
│   ├── ModelController.java
│   └── EvaluationController.java
│
├── dao/
│   ├── UserDAO.java
│   ├── ModelDAO.java
│   └── EvaluationDAO.java
│
├── dto/
│   ├── UserPreview.java
│   ├── ModelCreateDTO.java
│   ├── ModelPreviewDTO.java
│   └── EvaluationCreateDTO.java
├── model/
│   ├── User.java
│   ├── Location.java
│   ├── Model.java
│   └── Evaluation.java
│
└── service/
    ├── UserService.java
    ├── ModelService.java
    └── EvaluationService.java
```

### Architecture Layers

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains application business logic.
- **DAO:** Handles database operations using Spring Data JPA.
- **Model:** Defines database entities.
- **DTO:** Defines the data exchanged through the API.
- **Config:** Contains application configuration and initial test data.

## 4. Main Features

### Users Management

- Create a user.
- Retrieve users.
- Retrieve a user by ID.
- Update user information.
- Delete a user.

### Models Management

- Create a Machine Learning model.
- Retrieve models with pagination.
- Retrieve a model by ID.
- Retrieve models by owner.
- Retrieve models by tag.
- Update a model.
- Delete a model.

### Evaluations Management

- Create an evaluation for a model.
- Retrieve evaluations.
- Retrieve evaluations by model.
- Retrieve evaluations by user.
- Delete an evaluation.

## 5. Database

The application uses an H2 in-memory relational database.

Main entities:

- User
- Model
- Evaluation

Relationships:

- A user can own multiple models.
- A user can create multiple evaluations.
- A model can have multiple evaluations.

## 6. Installation and Execution

### Prerequisites

Make sure you have installed:

- Java 25
- Maven
- Git

### Clone the repository

```bash
git clone git@github.com:hamzaelhakkouni/ml-registry.git
cd ml-registry
```

### Run the application

Using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

Or using Maven:

```bash
mvn spring-boot:run
```

The application will start on:

```text
http://localhost:8080
```

## 7. Database Console

The H2 database console is available at:

```text
http://localhost:8080/h2-console
```

Use the JDBC URL and credentials configured in `application.properties`.

**Note:** The database is in memory. Its data is reset when the application stops.

## 8. API Testing

The REST API can be tested using Postman.

The main API resources are:

| Resource    | Base Endpoint      |
| ----------- | ------------------ |
| Users       | `/api/users`       |
| Models      | `/api/models`      |
| Evaluations | `/api/evaluations` |

## 9. Author

**HAMZA EL HAKKOUNI**

GitHub: [hamzaelhakkouni](https://github.com/hamzaelhakkouni)

## 10. Repository

Source code:

[https://github.com/hamzaelhakkouni/ml-registry](https://github.com/hamzaelhakkouni/ml-registry)
