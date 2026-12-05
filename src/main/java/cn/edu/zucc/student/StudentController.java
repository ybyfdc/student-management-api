package cn.edu.zucc.student;

import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Student> list() {
        return repository.list();
    }

    @GetMapping("/{sid}")
    public ResponseEntity<?> find(@PathVariable String sid) {
        return repository.find(sid)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> error(HttpStatus.NOT_FOUND, "未找到学号 " + sid + " 的学生。"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody Student input) {
        Student student = new Student(clean(input.sid()), clean(input.name()), clean(input.major()));
        if (!student.sid().matches("[0-9]{1,20}")) {
            throw new IllegalArgumentException("学号须为 1 至 20 位数字。");
        }
        if (student.name().isEmpty() || student.name().length() > 40 ||
            student.major().isEmpty() || student.major().length() > 80) {
            throw new IllegalArgumentException("请输入姓名和专业，长度分别不超过 40 和 80 字符。");
        }
        repository.insert(student);
        return student;
    }

    @DeleteMapping("/{sid}")
    public ResponseEntity<?> delete(@PathVariable String sid) {
        if (!repository.delete(sid)) {
            return error(HttpStatus.NOT_FOUND, "未找到学号 " + sid + " 的学生。");
        }
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorMessage> duplicate() {
        return error(HttpStatus.CONFLICT, "该学号已存在。");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorMessage> invalid(IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorMessage> invalidJson() {
        return error(HttpStatus.BAD_REQUEST, "请输入有效的学生信息。");
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static ResponseEntity<ErrorMessage> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorMessage(message));
    }

    public record ErrorMessage(String message) {}
}
