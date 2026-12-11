# Student Management REST API Using Spring Boot

| | |
|---|---|
| **Name** | Md. Shipon Ali |
| **Student ID** | IT-24028 |
| **Department** | ICT |
| **Semester** | 5th |
| **University** | MBSTU |
| **Teacher** | Dr. Ziaur Rahman, Professor |

---

## 1. Introduction

This assignment is a simple RESTful web application built with **Java and Spring Boot** to manage student information. It supports the four basic CRUD operations (Create, Read, Update, Delete) through REST API endpoints. REST is an architectural style where a client talks to a server over HTTP, using methods such as GET, POST, PUT and DELETE on URLs that represent resources. Here the resource is a *student*.

Student records are kept in memory using a `LinkedHashMap`, so no database is needed (data is cleared when the server restarts). The API was tested with **Postman**.

**Technologies used:** Java 17+, Spring Boot 3.5.7, Spring Web, Spring Validation, Maven, IntelliJ IDEA, Postman.

## 2. Project Structure

```
student-management-api/
├── pom.xml
├── README.md
├── screenshots/                 (Postman test screenshots)
└── src/main/
    ├── java/com/example/studentapi/
    │   ├── StudentManagementApplication.java   (main class)
    │   ├── model/Student.java                  (Student model + validation)
    │   └── controller/StudentController.java   (REST controller, CRUD)
    └── resources/application.properties        (server port 9090)
```

- **StudentManagementApplication**: starts the Spring Boot application.
- **Student**: model class with `id`, `name`, `email`, `department`, `semester`, with validation rules (required fields, valid email).
- **StudentController**: `@RestController` mapped to `/api/students`; implements all CRUD operations and returns responses using `ResponseEntity`.

## 3. API Endpoints

Base URL: `http://localhost:9090`

| HTTP Method | Endpoint | Description | Success Response |
|---|---|---|---|
| POST | `/api/students` | Add a student | 201 Created |
| GET | `/api/students` | Get all students | 200 OK |
| GET | `/api/students/{id}` | Get student by ID | 200 OK |
| PUT | `/api/students/{id}` | Update student | 200 OK |
| DELETE | `/api/students/{id}` | Delete student | 200 OK |

**Other status codes (bonus):** `404 Not Found` if the student ID does not exist, `409 Conflict` if a student with the same ID is added twice, and `400 Bad Request` if validation fails (for example a blank name or invalid email).

**Sample JSON (request and response):**

```json
{
  "id": 101,
  "name": "Rahim Ahmed",
  "email": "rahim@gmail.com",
  "department": "CSE",
  "semester": "5th"
}
```

## 4. How to Run

1. Install JDK 17 or newer and Maven (or use IntelliJ IDEA, which includes Maven support).
2. Open the project folder in IntelliJ and let Maven download the dependencies.
3. Run `StudentManagementApplication.java`, or use `mvn spring-boot:run` in a terminal.
4. The server starts on `http://localhost:9090`.

## 5. Postman Testing

### 5.1 POST: Add a student
`POST http://localhost:9090/api/students` returned **201 Created** with the saved student.

![POST add student](screenshots/1-post-add-student.png)

### 5.2 GET: Get all students
`GET http://localhost:9090/api/students` returns the list of all students with **200 OK**.

![GET all students](screenshots/2-get-all-students.png)

### 5.3 GET: Get student by ID
`GET http://localhost:9090/api/students/101` returned **200 OK** with the student's details.

![GET student by ID](screenshots/3-get-student-by-id.png)

### 5.4 PUT: Update a student
`PUT http://localhost:9090/api/students/101` with `"semester": "6th"` returned **200 OK** with the updated student.

![PUT update student](screenshots/4-put-update-student.png)

### 5.5 DELETE: Delete a student
`DELETE http://localhost:9090/api/students/101` returned **200 OK** with a success message.

![DELETE student](screenshots/5-delete-student.png)

## 6. Conclusion

In this assignment I built a Student Management REST API with Spring Boot and implemented all five required endpoints. I learned how to set up a Spring Boot project with Maven, create REST endpoints with `@RestController`, handle HTTP methods and path variables, return proper status codes using `ResponseEntity`, validate input, and test an API using Postman. Storing data in memory kept the project simple, and a database such as MySQL could be added later for permanent storage.
