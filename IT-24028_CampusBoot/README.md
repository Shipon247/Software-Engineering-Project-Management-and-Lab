# CampusBoot

A tiny Spring-Boot-like framework built with **Java Reflection** and **custom annotations** (Java 11+, no external libraries).

It shows that `@Component`, `@Value`, `@GetMapping` and friends are not magic: they are annotations that are read at runtime using reflection.

## Features

| Annotation   | Applies to | Purpose                                                      |
|--------------|------------|--------------------------------------------------------------|
| `@Component` | Class      | Marks a class to be created and managed by the container.    |
| `@Value`     | Field      | Injects a configuration value into the field.                |
| `@Range`     | Field      | Validates that an `int` field is between `min` and `max`.    |
| `@Route`     | Method     | Maps a URL path to a method.                                 |

All four annotations use `@Retention(RetentionPolicy.RUNTIME)` so they can be read by reflection.

## Project structure

| File                       | Description                                                                 |
|----------------------------|-----------------------------------------------------------------------------|
| `Component.java`           | `@Component` annotation (`String value() default ""`).                      |
| `Value.java`               | `@Value` annotation (`String value()` = config key).                        |
| `Range.java`               | `@Range` annotation (`min`, `max`, `message` default `"Value out of range"`). |
| `Route.java`               | `@Route` annotation (see note below).                                       |
| `Container.java`           | Mini IoC container: `scan`, `injectValues`, `getBean`.                      |
| `Validator.java`           | `static List<String> validate(Object obj)` for `@Range` fields.             |
| `Router.java`              | `String dispatch(Container c, String path)` for `@Route` methods.           |
| `GradeController.java`     | Starter code (unchanged).                                                   |
| `ReportPrinter.java`       | Starter code (unchanged, intentionally has no annotation).                  |
| `Student.java`             | Starter code (unchanged).                                                   |
| `Main.java`                | Starter code (unchanged), demo entry point.                                 |
| `answers.txt`              | Answers to the reflection questions (Part E).                               |

## How it works

- **Container** scans the given classes. A class with `@Component` is instantiated with its no-arg constructor and stored in a `Map<String,Object>`. The bean name is `value()`, or the simple class name with a lowercase first letter if `value()` is empty. `injectValues` finds `@Value` fields, converts the config string (`String` and `int` supported) and sets it with `setAccessible(true)`.
- **Validator** reads every `@Range` field and reports `fieldName - message (actual: value)` when the value is outside `[min, max]`.
- **Router** searches all beans for a method annotated with `@Route` whose path equals the request path, invokes it and returns the result, or `404 Not Found: <path>`.

## Build and run

Requires JDK 11 or newer.

```bash
mkdir out
javac -d out *.java
java -cp out Main
```

## Expected output

```
[Container] Registered: gradeController (GradeController)
[Container] Skipped: ReportPrinter (no @Component)
[Container] Injected: app.name -> GradeController.appName
[Container] Injected: app.passMark -> GradeController.passMark
--- Validation ---
VIOLATION: score - Score must be between 0 and 100 (actual: 120)
OK
VIOLATION: semester - Value out of range (actual: 15)
--- Routing ---
[Router] /hello -> Welcome to CampusBoot
[Router] /status -> Pass mark is 40
[Router] /unknown -> 404 Not Found: /unknown
```

## Note about `@Route`

The specification asks for an element named `path()`, but the starter code uses the shorthand `@Route("/hello")`. Java allows that shorthand only for an element named `value()`, so `@Route` declares both `path()` and `value()` (each defaults to `""`). The `Router` uses `path()` if it is set and falls back to `value()`.
