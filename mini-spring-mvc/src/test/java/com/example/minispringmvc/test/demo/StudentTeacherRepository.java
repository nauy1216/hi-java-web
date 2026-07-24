package com.example.minispringmvc.test.demo;

import com.example.minispring.annotation.Component;

import java.util.List;

/**
 * 学生和老师示例 Repository。
 *
 * <p>为了让 mini-spring-mvc 框架库保持纯净，这里先用内存数据模拟 student / teacher 表。
 * 真正接 MySQL 时，可以把这里替换成原生 JDBC 查询。</p>
 */
@Component
public class StudentTeacherRepository {
    private final List<Student> students = List.of(
            new Student(1, "Tom", 18, "Class A"),
            new Student(2, "Lucy", 19, "Class B")
    );
    private final List<Teacher> teachers = List.of(
            new Teacher(1, "Alice", "Math", "Professor"),
            new Teacher(2, "Bob", "English", "Lecturer")
    );

    /**
     * 查询所有学生。
     *
     * @return 学生列表
     */
    public List<Student> findStudents() {
        return students;
    }

    /**
     * 根据 ID 查询学生。
     *
     * @param id 学生 ID
     * @return 学生
     */
    public Student findStudentById(Integer id) {
        return students.stream()
                .filter(student -> student.toResponseText().startsWith(id + ","))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("student not found: " + id));
    }

    /**
     * 查询所有老师。
     *
     * @return 老师列表
     */
    public List<Teacher> findTeachers() {
        return teachers;
    }

    /**
     * 根据 ID 查询老师。
     *
     * @param id 老师 ID
     * @return 老师
     */
    public Teacher findTeacherById(Integer id) {
        return teachers.stream()
                .filter(teacher -> teacher.toResponseText().startsWith(id + ","))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("teacher not found: " + id));
    }
}
