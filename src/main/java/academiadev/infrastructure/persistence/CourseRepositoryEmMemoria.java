package academiadev.infrastructure.persistence;

import academiadev.application.repositories.CourseRepository;
import academiadev.domain.entities.Course;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CourseRepositoryEmMemoria implements CourseRepository {

    private final Map<String, Course> coursesByTitle = new LinkedHashMap<>();

    @Override
    public void save(Course course) {
        coursesByTitle.put(course.getTitle(), course);
    }

    @Override
    public Optional<Course> findByTitle(String title) {
        return Optional.ofNullable(coursesByTitle.get(title));
    }

    @Override
    public List<Course> findAll() {
        return new ArrayList<>(coursesByTitle.values());
    }
}
