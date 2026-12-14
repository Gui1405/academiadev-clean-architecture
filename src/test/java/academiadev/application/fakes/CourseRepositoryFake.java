package academiadev.application.fakes;

import academiadev.application.repositories.CourseRepository;
import academiadev.domain.entities.Course;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CourseRepositoryFake implements CourseRepository {

    private final Map<String, Course> courses = new LinkedHashMap<>();
    public int saves;

    @Override
    public void save(Course course) {
        saves++;
        courses.put(course.getTitle(), course);
    }

    @Override
    public Optional<Course> findByTitle(String title) {
        return Optional.ofNullable(courses.get(title));
    }

    @Override
    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }
}
