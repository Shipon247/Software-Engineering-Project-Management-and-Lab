GitHub Repo: https://github.com/<your-username>/<your-repo-name>

# Spring Boot Cognitive Skills Assessment: Answers

**Name:** Md. Shipon Ali

---

## Q1. Framework Basics (Main Class)

**Errors**
1. The class is missing `@SpringBootApplication`. Without it there is no componant scanning, no auto-configuration and no configuration class, so the context has nothing to load. With the web starter on the classpath, startup fails because there is no `ServletWebServerFactory` bean.
2. The imports are missing (`org.springframework.boot.SpringApplication` and `org.springframework.boot.autoconfigure.SpringBootApplication`).
3. Minor: `args` is not passed to `run()`, so command-line arguments are ignored.

**Fix**
```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

---

## Q2. Annotation: Stereotypes

**Problems**
- `OrderService` is annotated with `@Repository`, but it is a service, so it should use `@Service`. `@Repository` is meant for the persistance layer (it also adds exception translation).
- `OrderRepository` has no stereotype annotation (`@Repository`/`@Component`), so component scanning never registers it as a bean. Spring then throws `UnsatisfiedDependencyException` / `NoSuchBeanDefinitionException: No qualifying bean of type OrderRepository`.
- Imports are missing, and field injection is discouraged.

**Fix**
```java
@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {   // constructor injection
        this.orderRepository = orderRepository;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }
}

@Repository
public class OrderRepository {
    public List<Order> findAll() { return new ArrayList<>(); }
}
```

---

## Q3. Dependency Injection

**Runtime error:** `NullPointerException` at `gateway.init()`.

**Why:** Spring creates the object first (calls the construtor), and only afterwards injects `@Autowired` fields. When the constructor run, `gateway` is still `null`.

**Fix 1: Constructor injection**
```java
@Service
public class PaymentService {
    private final PaymentGateway gateway;

    public PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
        this.gateway.init();      // gateway is already injected here
    }
}
```

**Fix 2: Lifecycle callback (`@PostConstruct`)**
```java
@Service
public class PaymentService {
    @Autowired
    private PaymentGateway gateway;

    @PostConstruct               // runs after dependency injection is complete
    public void init() {
        gateway.init();
    }
}
```

---

## Q4. Dependency Injection: Ambiguity

**Exception:** `NoUniqueBeanDefinitionException` (wrapped in `UnsatisfiedDependencyException`). The application fails at startup.

**Cause:** `Notifier` have two implementations (`EmailNotifier` and `SmsNotifier`), both registered as beans. Spring cannot decide which one to inject into `AlertService`.

**Fix 1: `@Primary`** on the default implementation
```java
@Component
@Primary
public class EmailNotifier implements Notifier { ... }
```

**Fix 2: `@Qualifier`** at the injection point
```java
@Service
public class AlertService {
    private final Notifier notifier;

    public AlertService(@Qualifier("emailNotifier") Notifier notifier) {
        this.notifier = notifier;
    }
}
```

(Other options: inject `List<Notifier>` to use all of them, or use `@Profile`.)

---

## Q5. IoC: Bean Configuration

**What violates IoC:** `new AppConfig().dataSource()` creates the configuration class and the bean manually. The application code controls object creation instead of the Spring container.

**Why it is a problem**
- `@Configuration` classes are proxied by Spring (CGLIB) so `@Bean` methods return singletons. A manually created `AppConfig` is a plain, unproxied object.
- Each call creates a **new `HikariDataSource`** (a new connection pool), instead of reusing the container-managed singleton.
- The container's lifecyle management (initialization, destroy/close, property binding, post-processors) is bypassed, which causes connection leaks and wasted resources.

**Fix:** let the container inject the bean.
```java
@Service
public class ReportService {
    private final DataSource ds;

    public ReportService(DataSource ds) {   // injected by Spring
        this.ds = ds;
    }

    public void run() {
        // use ds
    }
}
```

---

## Q6. JPA: Entity Mapping

**Errors**
1. **Syntax:** missing semicolon after `private String email`.
2. **No primary key:** `id` has no `@Id`, and JPA requires every entity to have one (`No identifier specified for entity`).
3. **No ID generation strategy:** `@GeneratedValue` is missing (needed for auto-generated IDs).
4. Imports are missing (`jakarta.persistence.*`), and getters/setters are missing (needed for access and good practice).

**Fix**
```java
import jakarta.persistence.*;

@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "email")
    private String email;

    public Student() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
```

---

## Q7. JPA: Repository

**Errors**
1. It is declared as a `class`, but a Spring Data repository must be an **interface**.
2. A class cannot use `extends` with an interface (it would need `implements`), and Spring Data generates the implementation itself.
3. `JpaRepository<Student>` is missing the ID type. It needs two generics: `JpaRepository<Student, Long>`.
4. `findByNameAndAge(String name)` has two properties in the method name but only one parameter. It needs two parameters, and `Student` must actually have an `age` field.
5. `@Repository` is unnecessary on a Spring Data interface (it is detected automatically).

**Fix** (assuming `Student` has an `Integer age` field)
```java
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByNameAndAge(String name, Integer age);
}
```

---

## Q8. JDBC

**Problem 1: SQL injection.** The query is built by string concatenation, so input like `' OR '1'='1` changes the query. Use a `PreparedStatement` with parameters.

**Problem 2: Resource leak.** `Connection`, `Statement` and `ResultSet` is never closed, which exhausts connections. Use try-with-resources.

**Fix with plain JDBC**
```java
public List<String> getNames(String city) throws SQLException {
    String sql = "SELECT name FROM users WHERE city = ?";
    List<String> names = new ArrayList<>();

    try (Connection conn = DriverManager.getConnection(url, user, pass);
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, city);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        }
    }
    return names;
}
```

**Fix with Spring `JdbcTemplate`** (handles parameter binding and closing resources automatically)
```java
public List<String> getNames(String city) {
    return jdbcTemplate.queryForList(
        "SELECT name FROM users WHERE city = ?", String.class, city);
}
```

---

## Q9. REST API: Controller

**Errors**
1. `@Controller` is used instead of `@RestController`. Without `@ResponseBody`, Spring treats the returned `User` as a view name and tries to render a template, so the response is not JSON (error/404).
2. `getUser(Long id)` is missing `@PathVariable`. Without it, `id` is treated as a request parameter (`?id=`), so for `/api/users/5` the value are `null`.
3. `create(User user)` is missing `@RequestBody`. Without it, Spring binds `user` from form/query parameters, so the JSON body is ignored and `user` is an empty object.
4. Improvment: `POST` should return `201 Created`, and `@Autowired` field injection should be replaced by constructor injection.

**Fix**
```java
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@RequestBody User user) {
        return userService.save(user);
    }
}
```

---

## Q10. REST API: HTTP Semantics and Error Handling

**Problems**
1. **Unsafe `Optional` handling:** `repo.findById(id).get()` throws `NoSuchElementException` when the product do not exist, which gives a `500` error. It should return `404 Not Found`.
2. **Wrong HTTP method / URI:** `@PostMapping("/delete/{id}")` uses a verb in the URI and POST for deletion. REST uses `DELETE /api/products/{id}`.
3. **Wrong response/status codes:** returning the plain string `"deleted"` with `200` is poor design. A successful delete should return `204 No Content`, and a missing resource should return `404`. Also, `deleteById` on a missing ID may throw an exception.

**Fix**
```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        return repo.findById(id)
                   .map(ResponseEntity::ok)                    // 200 OK
                   .orElse(ResponseEntity.notFound().build()); // 404
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();          // 404
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();             // 204
    }
}
```

An alternative for `get` is `orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"))`, or a global `@RestControllerAdvice` for consistent error responses.
