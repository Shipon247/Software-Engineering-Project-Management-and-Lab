package com.example.studentapi.controller;

import com.example.studentapi.model.Student;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    // In-memory storage (no database needed). LinkedHashMap keeps insertion order.
    private final Map<Integer, Student> students = new LinkedHashMap<>();

    // POST /api/students -> Add a student
    @PostMapping
    public ResponseEntity<?> addStudent(@Valid @RequestBody Student student) {
        if (students.containsKey(student.getId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "Student with id " + student.getId() + " already exists"));
        }
        students.put(student.getId(), student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student); // 201
    }

    // GET /api/students -> Get all students
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(new ArrayList<>(students.values())); // 200
    }

    // GET /api/students/{id} -> Get student by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Integer id) {
        Student student = students.get(id);
        if (student == null) {
            return notFound(id);
        }
        return ResponseEntity.ok(student); // 200
    }

    // PUT /api/students/{id} -> Update student
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Integer id,
                                           @Valid @RequestBody Student updated) {
        Student existing = students.get(id);
        if (existing == null) {
            return notFound(id);
        }
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setDepartment(updated.getDepartment());
        existing.setSemester(updated.getSemester());
        return ResponseEntity.ok(existing); // 200
    }

    // DELETE /api/students/{id} -> Delete student
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Integer id) {
        if (students.remove(id) == null) {
            return notFound(id);
        }
        return ResponseEntity.ok(Map.of("message", "Student with id " + id + " deleted successfully"));
    }

    // ---------- helpers ----------

    private ResponseEntity<Map<String, String>> notFound(Integer id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Student with id " + id + " not found")); // 404
    }

    // Returns 400 with readable field errors when validation fails
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors); // 400
    }
}
