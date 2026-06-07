package com.example.session20_ex4.config;

import com.example.session20_ex4.entity.Course;
import com.example.session20_ex4.entity.Enrollment;
import com.example.session20_ex4.entity.Student;
import com.example.session20_ex4.repository.CourseRepository;
import com.example.session20_ex4.repository.EnrollmentRepository;
import com.example.session20_ex4.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StudentRepository studentRepository,
                           CourseRepository courseRepository,
                           EnrollmentRepository enrollmentRepository,
                           PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Only seed data if the database is empty
        if (studentRepository.count() > 0) {
            return;
        }

        // Create test student with BCrypt-encoded password
        Student student = new Student();
        student.setEmail("student@example.com");
        student.setPassword(passwordEncoder.encode("password123"));
        student.setFullName("Nguyen Van A");
        student.setIsActive(true);
        studentRepository.save(student);

        // Create courses
        Course course1 = new Course();
        course1.setTitle("Java Spring Boot");
        course1.setTotalLessons(20);
        courseRepository.save(course1);

        Course course2 = new Course();
        course2.setTitle("React Frontend");
        course2.setTotalLessons(15);
        courseRepository.save(course2);

        Course course3 = new Course();
        course3.setTitle("Database Design");
        course3.setTotalLessons(10);
        courseRepository.save(course3);

        // Create enrollments
        // Course 1: completed 100% (20/20)
        Enrollment enrollment1 = new Enrollment();
        enrollment1.setStudent(student);
        enrollment1.setCourse(course1);
        enrollment1.setLessonsCompleted(20);
        enrollment1.setEnrolledDate(LocalDate.of(2025, 1, 15));
        enrollmentRepository.save(enrollment1);

        // Course 2: in progress (8/15)
        Enrollment enrollment2 = new Enrollment();
        enrollment2.setStudent(student);
        enrollment2.setCourse(course2);
        enrollment2.setLessonsCompleted(8);
        enrollment2.setEnrolledDate(LocalDate.of(2025, 2, 1));
        enrollmentRepository.save(enrollment2);

        // Course 3: completed 100% (10/10)
        Enrollment enrollment3 = new Enrollment();
        enrollment3.setStudent(student);
        enrollment3.setCourse(course3);
        enrollment3.setLessonsCompleted(10);
        enrollment3.setEnrolledDate(LocalDate.of(2025, 3, 10));
        enrollmentRepository.save(enrollment3);

        System.out.println("=== Test data initialized successfully ===");
        System.out.println("Student: student@example.com / password123");
        System.out.println("Courses: Java Spring Boot (completed), React Frontend (in progress), Database Design (completed)");
    }
}
