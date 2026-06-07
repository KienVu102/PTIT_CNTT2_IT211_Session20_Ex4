package com.example.session20_ex4.dto;

import java.util.List;

public class ProgressResponse {
    private Integer totalLessonsCompleted;
    private List<String> completedCourseTitles;

    public ProgressResponse() {
    }

    public ProgressResponse(Integer totalLessonsCompleted, List<String> completedCourseTitles) {
        this.totalLessonsCompleted = totalLessonsCompleted;
        this.completedCourseTitles = completedCourseTitles;
    }

    public Integer getTotalLessonsCompleted() {
        return totalLessonsCompleted;
    }

    public void setTotalLessonsCompleted(Integer totalLessonsCompleted) {
        this.totalLessonsCompleted = totalLessonsCompleted;
    }

    public List<String> getCompletedCourseTitles() {
        return completedCourseTitles;
    }

    public void setCompletedCourseTitles(List<String> completedCourseTitles) {
        this.completedCourseTitles = completedCourseTitles;
    }
}
