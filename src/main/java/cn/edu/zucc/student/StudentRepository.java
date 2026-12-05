package cn.edu.zucc.student;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class StudentRepository {
    private static final RowMapper<Student> TO_STUDENT = (row, index) ->
        new Student(row.getString("sid"), row.getString("name"), row.getString("major"));

    private final JdbcTemplate jdbc;

    public StudentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Student> list() {
        return jdbc.query("SELECT sid, name, major FROM students ORDER BY sid", TO_STUDENT);
    }

    public Optional<Student> find(String sid) {
        return jdbc.query("SELECT sid, name, major FROM students WHERE sid = ?", TO_STUDENT, sid)
            .stream().findFirst();
    }

    public void insert(Student student) {
        jdbc.update("INSERT INTO students (sid, name, major) VALUES (?, ?, ?)",
            student.sid(), student.name(), student.major());
    }

    public boolean delete(String sid) {
        return jdbc.update("DELETE FROM students WHERE sid = ?", sid) == 1;
    }
}
