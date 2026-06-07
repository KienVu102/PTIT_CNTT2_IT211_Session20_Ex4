package com.example.session20_ex4.repository;

import com.example.session20_ex4.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
