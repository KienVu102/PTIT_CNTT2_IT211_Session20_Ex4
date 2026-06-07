package com.example.session20_ex4.service;

import com.example.session20_ex4.client.CertificateClient;
import com.example.session20_ex4.dto.CertificateResponse;
import com.example.session20_ex4.dto.ProgressResponse;
import com.example.session20_ex4.entity.Course;
import com.example.session20_ex4.entity.Enrollment;
import com.example.session20_ex4.entity.Student;
import com.example.session20_ex4.exception.CourseNotCompletedException;
import com.example.session20_ex4.repository.CourseRepository;
import com.example.session20_ex4.repository.EnrollmentRepository;
import com.example.session20_ex4.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StudyService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CertificateClient certificateClient;

    public StudyService(StudentRepository studentRepository,
                        EnrollmentRepository enrollmentRepository,
                        CourseRepository courseRepository,
                        CertificateClient certificateClient) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.certificateClient = certificateClient;
    }

    public ProgressResponse getMyProgress(Authentication authentication) {
        String email = authentication.getName();
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());

        // Stream API: Filter completed courses and map to their titles
        List<String> completedCourseTitles = enrollments.stream()
                .filter(enrollment -> {
                    Course course = enrollment.getCourse();
                    return enrollment.getLessonsCompleted() >= course.getTotalLessons();
                })
                .map(enrollment -> enrollment.getCourse().getTitle())
                .toList();

        // Stream API: Sum all completed lessons across all enrollments
        Integer totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();

        return new ProgressResponse(totalLessonsCompleted, completedCourseTitles);
    }

    public CertificateResponse claimCertificate(Long courseId, Authentication authentication) {
        String email = authentication.getName();
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        List<Enrollment> enrollments = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId);

        if (enrollments.isEmpty()) {
            throw new CourseNotCompletedException("Student is not enrolled in this course");
        }

        // Stream API: find the enrollment for this course
        Enrollment enrollment = enrollments.stream()
                .findFirst()
                .orElseThrow(() -> new CourseNotCompletedException("Student is not enrolled in this course"));

        if (enrollment.getLessonsCompleted() < course.getTotalLessons()) {
            throw new CourseNotCompletedException(
                    "Course not completed. Completed: " + enrollment.getLessonsCompleted() +
                    "/" + course.getTotalLessons() + " lessons"
            );
        }

        // Call OpenFeign to generate certificate
        Map<String, String> req = Map.of(
                "student_name", student.getFullName(),
                "course_title", course.getTitle()
        );

        Map<String, Object> certResponse = certificateClient.generateCertificate(req);

        // Extract certificate URL from response
        String certificateUrl = certResponse.getOrDefault("certificate_url",
                "https://certificates.elearning.com/" + student.getId() + "/" + courseId).toString();

        return new CertificateResponse("Certificate generated successfully", certificateUrl);
    }
}
